package io.github.barakes.neighbors.inbox;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.github.barakes.neighbors.limits.AttemptLimiter;
import io.github.barakes.neighbors.limits.ClientAddress;
import io.github.barakes.neighbors.limits.TooManyAttemptsException;

/**
 * For the developer only, with the admin password (ADMIN_TOKEN, from the environment only).
 * Without one set, there is no admin at all: every request is a 404, as if it didn't exist.
 * GET    /api/admin/inbox              -> {suggestions: [...], feedback: [...]}
 * DELETE /api/admin/suggestions/{id}   -> 204
 * DELETE /api/admin/feedback/{id}      -> 204
 * Header: Authorization: Bearer <ADMIN_TOKEN>. Wrong: 401; 5 wrong in 15 minutes from one address: 429.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    /** Long enough that guessing it is hopeless, even without the limit. */
    static final int TOKEN_MIN = 32;

    private final InboxService service;
    private final ClientAddress clientAddress;
    private final AttemptLimiter adminFailures;
    private final byte[] token;

    public AdminController(InboxService service, ClientAddress clientAddress,
                           @Qualifier("adminFailures") AttemptLimiter adminFailures,
                           @Value("${admin.token:}") String token) {
        this.service = service;
        this.clientAddress = clientAddress;
        this.adminFailures = adminFailures;
        // A short password is as good as none: then the admin is off.
        this.token = token.strip().length() >= TOKEN_MIN ? token.strip().getBytes(StandardCharsets.UTF_8) : null;
    }

    private void check(String authorization, HttpServletRequest http) {
        if (token == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        String address = clientAddress.of(http);
        if (adminFailures.isBlocked(address)) {
            throw new TooManyAttemptsException();
        }
        String given = authorization != null && authorization.startsWith("Bearer ") ? authorization.substring(7).strip() : "";
        // Compared in the same time whatever it is, so the time doesn't tell how much of it was right.
        if (!MessageDigest.isEqual(token, given.getBytes(StandardCharsets.UTF_8))) {
            adminFailures.record(address);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }

    @GetMapping("/inbox")
    public InboxService.Inbox inbox(@RequestHeader(value = "Authorization", required = false) String authorization,
                                    HttpServletRequest http) {
        check(authorization, http);
        return service.inbox();
    }

    @DeleteMapping("/suggestions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSuggestion(@RequestHeader(value = "Authorization", required = false) String authorization,
                                 @PathVariable long id, HttpServletRequest http) {
        check(authorization, http);
        service.deleteSuggestion(id);
    }

    @DeleteMapping("/feedback/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFeedback(@RequestHeader(value = "Authorization", required = false) String authorization,
                               @PathVariable long id, HttpServletRequest http) {
        check(authorization, http);
        service.deleteFeedback(id);
    }
}
