package io.github.barakes.neighbors.reminder;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneOffset;

/**
 * The hours a reminder may arrive in, in UTC, the same as the wake-up schedule (wake.yml).
 * <p>
 * On free hosting the server sleeps outside these hours, and a sleeping server can't send anything.
 * So a reminder is offered only if its time falls inside them, rather than promised and then sent late.
 * With a server that never sleeps, leave the hours empty: then any time is fine. Hours in UTC on purpose:
 * Israel moves its clocks twice a year, and the wake-up schedule (and the server) don't.
 */
public final class ReminderWindow {

    private final LocalTime from;
    private final LocalTime until;

    /** @param from start, "HH:mm" UTC, or empty for any time; @param until end, "HH:mm" UTC (may be past midnight) */
    public ReminderWindow(String from, String until) {
        boolean always = from == null || from.isBlank() || until == null || until.isBlank();
        this.from = always ? null : LocalTime.parse(from.trim());
        this.until = always ? null : LocalTime.parse(until.trim());
    }

    public static ReminderWindow always() {
        return new ReminderWindow("", "");
    }

    public boolean contains(Instant time) {
        if (from == null) {
            return true;
        }
        LocalTime t = time.atOffset(ZoneOffset.UTC).toLocalTime();
        return from.isBefore(until)
                ? !t.isBefore(from) && t.isBefore(until)
                // The hours go past midnight (for example 20:00 to 02:00).
                : !t.isBefore(from) || t.isBefore(until);
    }

    /** When the window opens, "HH:mm" UTC, or null for any time. The page shows it in local time. */
    public String from() {
        return from == null ? null : from.toString();
    }

    /** When the window closes, "HH:mm" UTC, or null for any time. */
    public String until() {
        return until == null ? null : until.toString();
    }
}
