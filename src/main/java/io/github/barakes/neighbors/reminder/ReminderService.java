package io.github.barakes.neighbors.reminder;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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

    public record Options(String publicKey, List<Integer> minutes, String fromUtc, String untilUtc) {
    }

    private final ReminderRepository reminders;
    private final Vapid vapid;
    private final PushTransport transport;
    private final ReminderWindow window;
    private final Clock clock;

    public ReminderService(ReminderRepository reminders, Vapid vapid, PushTransport transport,
                           ReminderWindow window, Clock clock) {
        this.reminders = reminders;
        this.vapid = vapid;
        this.transport = transport;
        this.window = window;
        this.clock = clock;
    }

    /** What the page may offer right now: the server's public key, and the choices whose time the server can keep. */
    public Options options() {
        Instant now = clock.instant();
        List<Integer> possible = CHOICES.stream()
                .filter(minutes -> window.contains(now.plus(Duration.ofMinutes(minutes))))
                .toList();
        return new Options(vapid.publicKey(), possible, window.from(), window.until());
    }

    /** One reminder per phone: asking again replaces the earlier one. */
    @Transactional
    public void schedule(String endpoint, String p256dh, String auth, Integer minutes) {
        checkEndpoint(endpoint);
        checkKeys(p256dh, auth);
        if (minutes == null || !CHOICES.contains(minutes)) {
            throw new InvalidReminderException("Reminders are in 15, 60 or 180 minutes");
        }
        Instant due = clock.instant().plus(Duration.ofMinutes(minutes));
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
