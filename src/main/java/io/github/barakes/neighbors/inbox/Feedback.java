package io.github.barakes.neighbors.inbox;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** How much the app helps (1-5), and what's missing. Either may be empty, not both. Nothing about who sent it. */
@Entity
@Table(name = "feedback")
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // SMALLINT in the table: without saying so, Hibernate expects INTEGER, and the server refuses to start.
    @JdbcTypeCode(SqlTypes.SMALLINT)
    private Integer rating;

    @Column(length = 500)
    private String missing;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Feedback() {
    }

    public Feedback(Integer rating, String missing, Instant createdAt) {
        this.rating = rating;
        this.missing = missing;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Integer getRating() {
        return rating;
    }

    public String getMissing() {
        return missing;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
