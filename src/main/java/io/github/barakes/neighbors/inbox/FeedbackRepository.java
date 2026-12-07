package io.github.barakes.neighbors.inbox;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    List<Feedback> findTop200ByOrderByCreatedAtDesc();

    @Modifying
    @Query("delete from Feedback f where f.createdAt < :before")
    int deleteOlderThan(Instant before);
}
