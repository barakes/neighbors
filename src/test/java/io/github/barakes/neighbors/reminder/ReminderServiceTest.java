package io.github.barakes.neighbors.reminder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.security.KeyPair;
import java.security.interfaces.ECPublicKey;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import io.github.barakes.neighbors.TestcontainersConfiguration;

/** Against a real, temporary PostgreSQL, with a clock the test moves and a push service that only listens. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ReminderServiceTest {

    private static final String PHONE = "https://fcm.googleapis.com/fcm/send/phone-1";
    private static final String OTHER_PHONE = "https://web.push.apple.com/phone-2";

    /** A clock the test moves forward. Years ahead, so the app's own every-minute run never sees these rows. */
    private static final class TestClock extends Clock {
        Instant now = Instant.parse("2030-01-10T15:00:00Z");

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    /** A push service that keeps what it was sent. */
    private static final class ListeningPushService implements PushTransport {
        record Sent(URI endpoint, Map<String, String> headers, byte[] body) {
        }

        final List<Sent> sent = new ArrayList<>();

        @Override
        public int send(URI endpoint, Map<String, String> headers, byte[] body) {
            sent.add(new Sent(endpoint, headers, body));
            return 201;
        }
    }

    @Autowired
    private ReminderRepository reminders;

    @Autowired
    private Vapid vapid;

    private final TestClock clock = new TestClock();
    private final ListeningPushService pushService = new ListeningPushService();
    private ReminderService service;
    private String p256dh;
    private final String auth = Base64.getUrlEncoder().withoutPadding().encodeToString(new byte[16]);

    @BeforeEach
    void setUp() {
        reminders.deleteAll();
        service = new ReminderService(reminders, vapid, pushService, ReminderWindow.always(), clock, "Asia/Jerusalem");
        KeyPair phoneKeys = WebPushCrypto.newKeyPair();
        p256dh = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(WebPushCrypto.encodePublic((ECPublicKey) phoneKeys.getPublic()));
    }

    @Test
    void aReminderIsSentOnceWhenItsTimeComes() {
        service.schedule(PHONE, p256dh, auth, 15);

        clock.advance(Duration.ofMinutes(14));
        service.sendDue();
        assertEquals(0, pushService.sent.size());

        clock.advance(Duration.ofMinutes(1));
        service.sendDue();
        service.sendDue();
        assertEquals(1, pushService.sent.size());
        assertEquals(0, reminders.count());

        ListeningPushService.Sent sent = pushService.sent.getFirst();
        assertEquals(URI.create(PHONE), sent.endpoint());
        assertTrue(sent.headers().get("Authorization").startsWith("vapid t="));
        assertEquals("aes128gcm", sent.headers().get("Content-Encoding"));
        assertEquals("900", sent.headers().get("TTL"));
        // salt, record size, key length, the message's key, then the text, its delimiter and the GCM tag.
        assertEquals(16 + 4 + 1 + 65 + ReminderService.PAYLOAD.length + 1 + 16, sent.body().length);
    }

    @Test
    void askingAgainReplacesTheEarlierReminder() {
        service.schedule(PHONE, p256dh, auth, 15);
        service.schedule(PHONE, p256dh, auth, 60);
        assertEquals(1, reminders.count());
        assertEquals(clock.now.plus(Duration.ofMinutes(60)), reminders.findByEndpoint(PHONE).orElseThrow().getDueAt());
    }

    @Test
    void doneCancelsTheReminder() {
        service.schedule(PHONE, p256dh, auth, 15);
        service.cancel(PHONE);
        service.cancel("https://fcm.googleapis.com/fcm/send/nothing-here");
        clock.advance(Duration.ofMinutes(15));
        service.sendDue();
        assertEquals(0, pushService.sent.size());
    }

    @Test
    void aReminderDueWhileTheServerSleptIsDropped() {
        service.schedule(PHONE, p256dh, auth, 15);
        clock.advance(Duration.ofMinutes(15).plus(ReminderService.TOO_LATE).plusMinutes(1));
        service.sendDue();
        assertEquals(0, pushService.sent.size());
        assertEquals(0, reminders.count());
    }

    @Test
    void onlyThePushServicesOfRealBrowsers() {
        for (String address : List.of(
                "http://fcm.googleapis.com/fcm/send/x",
                "https://example.com/x",
                "https://fcm.googleapis.com.example.com/x",
                "https://someone@fcm.googleapis.com/x",
                "https://fcm.googleapis.com:8443/x",
                "https://localhost/x",
                "not an address")) {
            assertThrows(InvalidReminderException.class, () -> service.schedule(address, p256dh, auth, 15), address);
        }
        service.schedule(OTHER_PHONE, p256dh, auth, 15);
        service.schedule("https://updates.push.services.mozilla.com/wpush/v2/x", p256dh, auth, 15);
        assertEquals(2, reminders.count());
    }

    @Test
    void thePhonesKeysMustFit() {
        assertThrows(InvalidReminderException.class, () -> service.schedule(PHONE, "not-a-key", auth, 15));
        assertThrows(InvalidReminderException.class, () -> service.schedule(PHONE, p256dh, "c2hvcnQ", 15));
        assertThrows(InvalidReminderException.class, () -> service.schedule(PHONE, null, auth, 15));
    }

    @Test
    void onlyTheOfferedTimes() {
        assertThrows(InvalidReminderException.class, () -> service.schedule(PHONE, p256dh, auth, 5));
        assertThrows(InvalidReminderException.class, () -> service.schedule(PHONE, p256dh, auth, null));
    }

    @Test
    void onlyTimesWhenTheServerIsAwake() {
        service = new ReminderService(reminders, vapid, pushService, new ReminderWindow("14:00", "22:00"), clock, "Asia/Jerusalem");
        clock.now = Instant.parse("2030-01-10T21:30:00Z");

        assertEquals(List.of(15), service.options().minutes());
        assertThrows(InvalidReminderException.class, () -> service.schedule(PHONE, p256dh, auth, 60));
        service.schedule(PHONE, p256dh, auth, 15);
        assertEquals(1, reminders.count());
    }

    @Test
    void theOptionsCarryTheServersPublicKey() {
        assertEquals(vapid.publicKey(), service.options().publicKey());
        assertEquals(ReminderService.CHOICES, service.options().minutes());
    }

    @Test
    void onePhonesBrokenKeysDontStopTheOthers() {
        // Stored directly, as if the keys broke after they were checked.
        reminders.save(new Reminder(OTHER_PHONE, "broken", auth, clock.now.plus(Duration.ofMinutes(15))));
        service.schedule(PHONE, p256dh, auth, 15);
        clock.advance(Duration.ofMinutes(15));
        service.sendDue();
        assertEquals(1, pushService.sent.size());
        assertEquals(URI.create(PHONE), pushService.sent.getFirst().endpoint());
        assertEquals(0, reminders.count());
    }

    // --- "Today at..." ---

    private ReminderService awakeFromFourInWinter() {
        // 14:00-22:00 UTC: 16:00-00:00 in Israel in winter, 17:00-01:00 in summer.
        return new ReminderService(reminders, vapid, pushService, new ReminderWindow("14:00", "22:00"), clock, "Asia/Jerusalem");
    }

    @Test
    void inTheMorningAnyTimeThisEveningCanBePicked() {
        service = awakeFromFourInWinter();
        clock.now = Instant.parse("2030-01-10T09:45:00Z"); // 11:45 in Israel
        ReminderService.Options options = service.options();
        assertEquals(List.of(), options.minutes());
        // From 16:30 (awake for half an hour by then) to 23:59 in Israel.
        assertEquals("2030-01-10T14:30:00Z", options.earliest());
        assertEquals("2030-01-10T21:59:00Z", options.latest());
    }

    @Test
    void inTheEveningFromTenMinutesFromNow() {
        service = awakeFromFourInWinter();
        clock.now = Instant.parse("2030-01-10T16:10:30Z"); // 18:10:30 in Israel
        assertEquals("2030-01-10T16:21:00Z", service.options().earliest());
    }

    @Test
    void inSummerFromHalfAnHourAfterTheServerWakes() {
        service = awakeFromFourInWinter();
        clock.now = Instant.parse("2030-07-10T09:00:00Z"); // 12:00 in Israel, summer time
        // The server wakes at 17:00 in Israel (14:00 UTC), and today ends at midnight in Israel (21:00 UTC).
        assertEquals("2030-07-10T14:30:00Z", service.options().earliest());
        assertEquals("2030-07-10T20:59:00Z", service.options().latest());
    }

    @Test
    void lateAtNightThereIsNoTimeLeftToday() {
        service = awakeFromFourInWinter();
        clock.now = Instant.parse("2030-01-10T21:55:00Z"); // 23:55 in Israel
        assertNull(service.options().earliest());
    }

    @Test
    void aMorningRequestForTheEveningIsSentInTheEvening() {
        service = awakeFromFourInWinter();
        clock.now = Instant.parse("2030-01-10T09:45:00Z");
        service.schedule(PHONE, p256dh, auth, null, "2030-01-10T16:05:00Z"); // 18:05, any minute

        clock.now = Instant.parse("2030-01-10T16:04:00Z");
        service.sendDue();
        assertEquals(0, pushService.sent.size());

        clock.now = Instant.parse("2030-01-10T16:05:00Z");
        service.sendDue();
        assertEquals(1, pushService.sent.size());
    }

    @Test
    void onlyTodayAndOnlyWhenTheServerCanKeepIt() {
        service = awakeFromFourInWinter();
        clock.now = Instant.parse("2030-01-10T09:45:00Z");
        // Before the server is awake, tomorrow, too soon, not a time, no time.
        assertThrows(InvalidReminderException.class, () -> service.schedule(PHONE, p256dh, auth, null, "2030-01-10T14:10:00Z"));
        assertThrows(InvalidReminderException.class, () -> service.schedule(PHONE, p256dh, auth, null, "2030-01-11T16:00:00Z"));
        assertThrows(InvalidReminderException.class, () -> service.schedule(PHONE, p256dh, auth, null, "2030-01-10T09:50:00Z"));
        assertThrows(InvalidReminderException.class, () -> service.schedule(PHONE, p256dh, auth, null, "tonight"));
        assertThrows(InvalidReminderException.class, () -> service.schedule(PHONE, p256dh, auth, null, null));
        assertEquals(0, reminders.count());
    }
}
