package io.github.barakes.neighbors.reminder;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;

class ReminderWindowTest {

    @Test
    void hoursWithinOneDay() {
        ReminderWindow window = new ReminderWindow("14:00", "22:00");
        assertTrue(window.contains(Instant.parse("2026-11-29T14:00:00Z")));
        assertTrue(window.contains(Instant.parse("2026-11-29T21:59:00Z")));
        assertFalse(window.contains(Instant.parse("2026-11-29T22:00:00Z")));
        assertFalse(window.contains(Instant.parse("2026-11-29T13:59:00Z")));
    }

    @Test
    void hoursPastMidnight() {
        ReminderWindow window = new ReminderWindow("20:00", "02:00");
        assertTrue(window.contains(Instant.parse("2026-11-29T23:30:00Z")));
        assertTrue(window.contains(Instant.parse("2026-11-30T01:00:00Z")));
        assertFalse(window.contains(Instant.parse("2026-11-30T03:00:00Z")));
        assertFalse(window.contains(Instant.parse("2026-11-29T12:00:00Z")));
    }

    @Test
    void emptyHoursMeanAnyTime() {
        ReminderWindow window = ReminderWindow.always();
        assertTrue(window.contains(Instant.parse("2026-11-29T04:00:00Z")));
        assertTrue(window.contains(Instant.parse("2026-11-29T16:00:00Z")));
    }
}
