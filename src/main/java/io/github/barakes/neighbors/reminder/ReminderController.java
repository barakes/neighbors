package io.github.barakes.neighbors.reminder;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.github.barakes.neighbors.limits.AttemptLimiter;
import io.github.barakes.neighbors.limits.ClientAddress;
import io.github.barakes.neighbors.limits.TooManyAttemptsException;

/**
 * No account needed: a reminder belongs to a phone, not to a person.
 * GET  /api/reminders/options  -> {"publicKey","minutes":[...],"earliest","latest","fromUtc","untilUtc"}
 * POST /api/reminders          {"endpoint","p256dh","auth","minutes"} or {..., "at":"a time today, earliest..latest"}
 *                              -> 201; 400; 429 too many from one address
 * POST /api/reminders/cancel   {"endpoint"} -> 204
 */
@RestController
@RequestMapping("/api/reminders")
public class ReminderController {

    public record ReminderRequest(String endpoint, String p256dh, String auth, Integer minutes, String at) {
    }

    public record CancelRequest(String endpoint) {
    }

    private final ReminderService service;
    private final ClientAddress clientAddress;
    private final AttemptLimiter reminderRequests;

    public ReminderController(ReminderService service, ClientAddress clientAddress,
                              @Qualifier("reminderRequests") AttemptLimiter reminderRequests) {
        this.service = service;
        this.clientAddress = clientAddress;
        this.reminderRequests = reminderRequests;
    }

    @GetMapping("/options")
    public ReminderService.Options options() {
        return service.options();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void schedule(@RequestBody ReminderRequest request, HttpServletRequest http) {
        String address = clientAddress.of(http);
        if (reminderRequests.isBlocked(address)) {
            throw new TooManyAttemptsException();
        }
        reminderRequests.record(address);
        service.schedule(request.endpoint(), request.p256dh(), request.auth(), request.minutes(), request.at());
    }

    @PostMapping("/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@RequestBody CancelRequest request) {
        service.cancel(request.endpoint());
    }
}
