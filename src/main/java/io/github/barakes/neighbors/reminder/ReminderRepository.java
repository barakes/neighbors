package io.github.barakes.neighbors.reminder;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    Optional<Reminder> findByEndpoint(String endpoint);

    List<Reminder> findByDueAtLessThanEqual(Instant time);
}
