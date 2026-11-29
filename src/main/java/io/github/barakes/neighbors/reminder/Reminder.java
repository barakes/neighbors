package io.github.barakes.neighbors.reminder;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** One phone's reminder: where to send it, the keys to encrypt it for that phone, and when. */
@Entity
@Table(name = "reminders")
public class Reminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 1000)
    private String endpoint;

    @Column(nullable = false, length = 100)
    private String p256dh;

    @Column(nullable = false, length = 50)
    private String auth;

    @Column(name = "due_at", nullable = false)
    private Instant dueAt;

    protected Reminder() {
        // for JPA
    }

    public Reminder(String endpoint, String p256dh, String auth, Instant dueAt) {
        this.endpoint = endpoint;
        this.p256dh = p256dh;
        this.auth = auth;
        this.dueAt = dueAt;
    }

    /** The same phone asked again: the new keys and time replace the old ones. */
    public void replace(String p256dh, String auth, Instant dueAt) {
        this.p256dh = p256dh;
        this.auth = auth;
        this.dueAt = dueAt;
    }

    public Long getId() {
        return id;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public String getP256dh() {
        return p256dh;
    }

    public String getAuth() {
        return auth;
    }

    public Instant getDueAt() {
        return dueAt;
    }
}
