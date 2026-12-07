package io.github.barakes.neighbors.reminder;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * "Remind me later" for a task someone picked (the professional's answer to question 16: "as agreed, we remind").
 * <p>
 * Only when the person asked, once, and never about not having come in. The server keeps the phone's push address
 * and keys and the time, nothing else: the task stays on the phone, and the message says only that the task is
 * waiting. A reminder is sent once and deleted; one that comes due while the server slept is dropped, because a
 * reminder hours late helps nobody.
 */
@Service
public class ReminderService {

    /** "In 15 minutes", "in an hour", "in 3 hours". */
    public static final List<Integer> CHOICES = List.of(15, 60, 180);

    /**
     * "Today at...": any minute the person picks, in their own time zone (second review: the person decides when,
     * not four fixed times). Someone who picks a task in the morning can ask for the evening. Only today, still
     * ahead, and inside the awake hours.
     *
     * A time of day is offered only if the server has been awake for this long by then: the scheduled wake-up
     * (GitHub Actions) sometimes starts a few minutes late.
     */
    static final Duration AWAKE_BEFORE = Duration.ofMinutes(30);

    /** A time of day closer than this is not offered: "in 15 minutes" is there for that. */
    static final Duration NOT_SOONER_THAN = Duration.ofMinutes(10);

    /** Later than this after its time, a reminder is dropped instead of sent. */
    static final Duration TOO_LATE = Duration.ofMinutes(15);

    /** How long the push service keeps trying to reach a phone that's off: the same 15 minutes. */
    static final int TTL_SECONDS = 15 * 60;

    /**
     * The push services of the browsers people use. Any other address is refused: otherwise anyone could make
     * the server send requests wherever they like (to its own network, for example).
     */
    private static final List<String> PUSH_HOSTS = List.of("fcm.googleapis.com", "updates.push.services.mozilla.com");
    private static final List<String> PUSH_HOST_ENDINGS = List.of(".push.apple.com", ".notify.windows.com");

    /** What the phone receives: only that it's a task reminder. The words are in sw.js, with the rest of the texts. */
    static final byte[] PAYLOAD = "{\"kind\":\"task\"}".getBytes(StandardCharsets.UTF_8);

    /**
     * earliest, latest: the first and last minute today that "today at..." can be (ISO instants, "2026-11-29T14:30:00Z"),
     * or null when no time today is possible any more. The page shows them in the reader's own clock.
     */
    public record Options(String publicKey, List<Integer> minutes, String earliest, String latest, String fromUtc, String untilUtc) {
    }

    private final ReminderRepository reminders;
    private final Vapid vapid;
    private final PushTransport transport;
    private final ReminderWindow window;
    private final Clock clock;
    private final ZoneId zone;

    public ReminderService(ReminderRepository reminders, Vapid vapid, PushTransport transport,
                           ReminderWindow window, Clock clock,
                           @Value("${reminders.zone:Asia/Jerusalem}") String zone) {
        this.reminders = reminders;
        this.vapid = vapid;
        this.transport = transport;
        this.window = window;
        this.clock = clock;
        this.zone = ZoneId.of(zone);
    }

    /** What the page may offer right now: the server's public key, and the choices whose time the server can keep. */
    public Options options() {
        Instant now = clock.instant();
        List<Integer> possible = CHOICES.stream()
                .filter(minutes -> window.contains(now.plus(Duration.ofMinutes(minutes))))
                .toList();
        List<Instant> range = today(now);
        return new Options(vapid.publicKey(), possible,
                range.isEmpty() ? null : range.getFirst().toString(),
                range.isEmpty() ? null : range.getLast().toString(),
                window.from(), window.until());
    }

    /** A time the server can keep: inside the awake hours, and awake for a while already by then. */
    private boolean canKeep(Instant time) {
        return window.contains(time) && window.contains(time.minus(AWAKE_BEFORE));
    }

    /** The soonest minute "today at..." may be: not sooner than NOT_SOONER_THAN from now, on a whole minute. */
    private Instant soonest(Instant now) {
        Instant t = now.plus(NOT_SOONER_THAN);
        Instant whole = t.truncatedTo(ChronoUnit.MINUTES);
        return whole.equals(t) ? whole : whole.plus(1, ChronoUnit.MINUTES);
    }

    /**
     * The first and last minute today that "today at..." can be, or nothing. Minute by minute to the end of today:
     * the first run of minutes the server can keep (with hours past midnight there could be two; the first is enough).
     */
    private List<Instant> today(Instant now) {
        Instant midnight = now.atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant();
        Instant first = null;
        Instant last = null;
        for (Instant t = soonest(now); t.isBefore(midnight); t = t.plus(1, ChronoUnit.MINUTES)) {
            if (canKeep(t)) {
                if (first == null) {
                    first = t;
                }
                last = t;
            } else if (first != null) {
                break;
            }
        }
        return first == null ? List.of() : List.of(first, last);
    }

    public void schedule(String endpoint, String p256dh, String auth, Integer minutes) {
        schedule(endpoint, p256dh, auth, minutes, null);
    }

    /**
     * One reminder per phone: asking again replaces the earlier one.
     * Either minutes from now, or a time today ("at") that the person picked, on a whole minute.
     */
    @Transactional
    public void schedule(String endpoint, String p256dh, String auth, Integer minutes, String at) {
        checkEndpoint(endpoint);
        checkKeys(p256dh, auth);
        Instant now = clock.instant();
        Instant due;
        if (minutes != null) {
            if (!CHOICES.contains(minutes)) {
                throw new InvalidReminderException("Reminders are in 15, 60 or 180 minutes");
            }
            due = now.plus(Duration.ofMinutes(minutes));
        } else if (at != null) {
            try {
                due = Instant.parse(at).truncatedTo(ChronoUnit.MINUTES);
            } catch (DateTimeParseException e) {
                throw new InvalidReminderException("Not a time");
            }
            if (!due.atZone(zone).toLocalDate().equals(now.atZone(zone).toLocalDate())) {
                throw new InvalidReminderException("Reminders are for today");
            }
            if (due.isBefore(soonest(now))) {
                throw new InvalidReminderException("That's too soon: in 15 minutes is there for that");
            }
            if (!canKeep(due)) {
                throw new InvalidReminderException("That time is outside the hours reminders can be sent");
            }
        } else {
            throw new InvalidReminderException("When?");
        }
        if (!window.contains(due)) {
            throw new InvalidReminderException("That time is outside the hours reminders can be sent");
        }
        Reminder reminder = reminders.findByEndpoint(endpoint).orElse(null);
        if (reminder == null) {
            reminder = new Reminder(endpoint, p256dh, auth, due);
        } else {
            reminder.replace(p256dh, auth, due);
        }
        // Saved explicitly, not left to the transaction noticing the change: it must hold however this is called.
        reminders.save(reminder);
    }

    /** "Done", or the person changed their mind: no reminder. Nothing to cancel is fine too. */
    @Transactional
    public void cancel(String endpoint) {
        if (endpoint != null) {
            reminders.findByEndpoint(endpoint).ifPresent(reminders::delete);
        }
    }

    /** Every minute: send what's due. Each reminder is deleted before it's sent, so it's never sent twice. */
    @Scheduled(fixedRate = 60_000)
    public void sendDue() {
        Instant now = clock.instant();
        for (Reminder reminder : reminders.findByDueAtLessThanEqual(now)) {
            reminders.delete(reminder);
            if (now.isAfter(reminder.getDueAt().plus(TOO_LATE))) {
                continue;
            }
            send(reminder, now);
        }
    }

    private void send(Reminder reminder, Instant now) {
        try {
            URI endpoint = URI.create(reminder.getEndpoint());
            byte[] body = WebPushCrypto.encrypt(PAYLOAD, base64url(reminder.getP256dh()), base64url(reminder.getAuth()));
            Map<String, String> headers = Map.of(
                    "Authorization", vapid.authorization(endpoint, now),
                    "Content-Encoding", "aes128gcm",
                    "Content-Type", "application/octet-stream",
                    "TTL", String.valueOf(TTL_SECONDS),
                    "Urgency", "normal");
            // The answer doesn't change anything: the reminder is already gone. A phone that unsubscribed
            // (404 or 410) has nothing left here to clean up.
            transport.send(endpoint, headers, body);
        } catch (RuntimeException e) {
            // One phone's broken keys must not stop the reminders of everyone else.
        }
    }

    static URI checkEndpoint(String endpoint) {
        if (endpoint == null || endpoint.length() > 1000) {
            throw new InvalidReminderException("No push address");
        }
        URI uri;
        try {
            uri = new URI(endpoint);
        } catch (URISyntaxException e) {
            throw new InvalidReminderException("Not an address");
        }
        boolean plainHttps = "https".equals(uri.getScheme()) && uri.getHost() != null
                && uri.getUserInfo() == null && (uri.getPort() == -1 || uri.getPort() == 443);
        if (!plainHttps) {
            throw new InvalidReminderException("A push address is plain https");
        }
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        boolean known = PUSH_HOSTS.contains(host) || PUSH_HOST_ENDINGS.stream().anyMatch(host::endsWith);
        if (!known) {
            throw new InvalidReminderException("Not a push service this server sends to");
        }
        return uri;
    }

    private static void checkKeys(String p256dh, String auth) {
        try {
            if (p256dh == null || auth == null || p256dh.length() > 100 || auth.length() > 50) {
                throw new IllegalArgumentException();
            }
            WebPushCrypto.decodePublic(base64url(p256dh));
            if (base64url(auth).length != 16) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException e) {
            throw new InvalidReminderException("The phone's keys don't fit");
        }
    }

    private static byte[] base64url(String text) {
        return Base64.getUrlDecoder().decode(text);
    }
}
