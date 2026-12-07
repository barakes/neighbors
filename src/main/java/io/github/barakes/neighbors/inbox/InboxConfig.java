package io.github.barakes.neighbors.inbox;

import java.time.Clock;
import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Scheduled;

import io.github.barakes.neighbors.limits.AttemptLimiter;

@Configuration
public class InboxConfig {

    private final AttemptLimiter inboxSends;
    private final AttemptLimiter adminFailures;

    public InboxConfig(Clock clock) {
        // A person sends a suggestion or feedback now and then: 10 an hour from one address is plenty,
        // and stops anyone filling the table.
        this.inboxSends = new AttemptLimiter(10, Duration.ofHours(1), clock);
        // Guessing the admin password: 5 wrong in 15 minutes from one address, then wait.
        this.adminFailures = new AttemptLimiter(5, Duration.ofMinutes(15), clock);
    }

    @Bean
    public AttemptLimiter inboxSends() {
        return inboxSends;
    }

    @Bean
    public AttemptLimiter adminFailures() {
        return adminFailures;
    }

    @Scheduled(fixedRate = 15 * 60 * 1000)
    public void forgetOldAttempts() {
        inboxSends.forgetOld();
        adminFailures.forgetOld();
    }
}
