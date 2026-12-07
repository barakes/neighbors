package io.github.barakes.neighbors.inbox;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface SuggestionRepository extends JpaRepository<Suggestion, Long> {

    List<Suggestion> findTop200ByOrderByCreatedAtDesc();

    @Modifying
    @Query("delete from Suggestion s where s.createdAt < :before")
    int deleteOlderThan(Instant before);
}
