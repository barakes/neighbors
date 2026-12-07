package io.github.barakes.neighbors.inbox;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * What people choose to send the developer: a task of their own to offer everyone, and feedback (second review).
 * Only when the person presses "send"; nothing ties it to them. The developer reads it on the admin page, adds
 * good tasks to everyone in the code, and deletes what was handled. Anything left goes after 180 days.
 */
@Service
public class InboxService {

    /** The same 40 characters as the "something else" field on the page. */
    static final int SUGGESTION_MAX = 40;
    static final int MISSING_MAX = 500;
    static final Duration KEEP = Duration.ofDays(180);

    public record Inbox(List<SuggestionView> suggestions, List<FeedbackView> feedback) {
    }

    public record SuggestionView(long id, String text, Instant at) {
    }

    public record FeedbackView(long id, Integer rating, String missing, Instant at) {
    }

    private final SuggestionRepository suggestions;
    private final FeedbackRepository feedback;
    private final Clock clock;

    public InboxService(SuggestionRepository suggestions, FeedbackRepository feedback, Clock clock) {
        this.suggestions = suggestions;
        this.feedback = feedback;
        this.clock = clock;
    }

    /**
     * Text as people typed it, made safe to keep: line breaks and other control characters become spaces,
     * runs of spaces one space, and the ends trimmed. Null for nothing.
     */
    static String clean(String text) {
        if (text == null) {
            return null;
        }
        String cleaned = text.replaceAll("\\p{Cntrl}", " ").replaceAll("\\s+", " ").strip();
        return cleaned.isEmpty() ? null : cleaned;
    }

    @Transactional
    public void suggest(String text) {
        String task = clean(text);
        if (task == null || task.length() < 2) {
            throw new InvalidInboxException("A task is a few words");
        }
        if (task.length() > SUGGESTION_MAX) {
            throw new InvalidInboxException("A task is at most " + SUGGESTION_MAX + " characters");
        }
        suggestions.save(new Suggestion(task, clock.instant()));
    }

    @Transactional
    public void feedback(Integer rating, String missing) {
        String words = clean(missing);
        if (rating != null && (rating < 1 || rating > 5)) {
            throw new InvalidInboxException("The rating is 1 to 5");
        }
        if (rating == null && words == null) {
            throw new InvalidInboxException("A rating, or a few words, or both");
        }
        if (words != null && words.length() > MISSING_MAX) {
            throw new InvalidInboxException("At most " + MISSING_MAX + " characters");
        }
        feedback.save(new Feedback(rating, words, clock.instant()));
    }

    /** The newest first, at most 200 of each. */
    @Transactional(readOnly = true)
    public Inbox inbox() {
        return new Inbox(
                suggestions.findTop200ByOrderByCreatedAtDesc().stream()
                        .map(s -> new SuggestionView(s.getId(), s.getText(), s.getCreatedAt())).toList(),
                feedback.findTop200ByOrderByCreatedAtDesc().stream()
                        .map(f -> new FeedbackView(f.getId(), f.getRating(), f.getMissing(), f.getCreatedAt())).toList());
    }

    /** Handled: gone. Already gone is fine too. */
    @Transactional
    public void deleteSuggestion(long id) {
        suggestions.deleteById(id);
    }

    @Transactional
    public void deleteFeedback(long id) {
        feedback.deleteById(id);
    }

    /** Every night: nothing stays longer than 180 days, handled or not. */
    @Scheduled(cron = "0 30 3 * * *")
    @Transactional
    public void forgetOld() {
        Instant before = clock.instant().minus(KEEP);
        suggestions.deleteOlderThan(before);
        feedback.deleteOlderThan(before);
    }
}
