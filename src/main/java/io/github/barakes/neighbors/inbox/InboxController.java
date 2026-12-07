package io.github.barakes.neighbors.inbox;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.github.barakes.neighbors.limits.AttemptLimiter;
import io.github.barakes.neighbors.limits.ClientAddress;
import io.github.barakes.neighbors.limits.TooManyAttemptsException;

/**
 * No account: anyone can send, and nothing about them is kept.
 * POST /api/suggestions {"text"}             -> 204; 400; 429 too many from one address
 * POST /api/feedback    {"rating","missing"} -> 204; 400; 429
 */
@RestController
public class InboxController {

    public record SuggestionRequest(String text) {
    }

    public record FeedbackRequest(Integer rating, String missing) {
    }

    private final InboxService service;
    private final ClientAddress clientAddress;
    private final AttemptLimiter inboxSends;

    public InboxController(InboxService service, ClientAddress clientAddress,
                           @Qualifier("inboxSends") AttemptLimiter inboxSends) {
        this.service = service;
        this.clientAddress = clientAddress;
        this.inboxSends = inboxSends;
    }

    /** The address is used only for the limit, in memory: it's never written anywhere. */
    private void countSend(HttpServletRequest http) {
        String address = clientAddress.of(http);
        if (inboxSends.isBlocked(address)) {
            throw new TooManyAttemptsException();
        }
        inboxSends.record(address);
    }

    @PostMapping("/api/suggestions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void suggest(@RequestBody SuggestionRequest request, HttpServletRequest http) {
        countSend(http);
        service.suggest(request.text());
    }

    @PostMapping("/api/feedback")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void feedback(@RequestBody FeedbackRequest request, HttpServletRequest http) {
        countSend(http);
        service.feedback(request.rating(), request.missing());
    }
}
