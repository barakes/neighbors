package io.github.barakes.neighbors.reminder;

import java.time.Clock;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

import io.github.barakes.neighbors.limits.AttemptLimiter;

@Configuration
public class ReminderConfig {

    private final AttemptLimiter reminderRequests;

    public ReminderConfig(Clock clock) {
        // A person asks for a reminder now and then; 20 an hour from one address is far more than that.
        this.reminderRequests = new AttemptLimiter(20, Duration.ofHours(1), clock);
    }

    /** The server refuses to start without its VAPID keys, like it does without the ladder key. */
    @Bean
    public Vapid vapid(@Value("${reminders.vapid-public-key:}") String publicKey,
                       @Value("${reminders.vapid-private-key:}") String privateKey,
                       @Value("${reminders.vapid-subject:}") String subject) {
        if (publicKey.isBlank() || privateKey.isBlank()) {
            throw new IllegalStateException(
                    "VAPID_PUBLIC_KEY and VAPID_PRIVATE_KEY are missing. Make them once with VapidKeyGenerator.");
        }
        return new Vapid(publicKey.trim(), privateKey.trim(), subject.trim());
    }

    @Bean
    public ReminderWindow reminderWindow(@Value("${reminders.awake-from-utc:}") String from,
                                         @Value("${reminders.awake-until-utc:}") String until) {
        return new ReminderWindow(from, until);
    }

    @Bean
    public AttemptLimiter reminderRequests() {
        return reminderRequests;
    }

    @Scheduled(fixedRate = 15 * 60 * 1000)
    public void forgetOldRequests() {
        reminderRequests.forgetOld();
    }
}
