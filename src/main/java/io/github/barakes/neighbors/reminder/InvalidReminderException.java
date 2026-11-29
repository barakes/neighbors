package io.github.barakes.neighbors.reminder;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Not a push address the server will send to, keys that don't fit, or a time it can't keep. Answered with 400. */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidReminderException extends RuntimeException {

    public InvalidReminderException(String message) {
        super(message);
    }
}
