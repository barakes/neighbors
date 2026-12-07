package io.github.barakes.neighbors.inbox;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** A suggestion or feedback that isn't one: empty, too long, or a rating out of 1-5. */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidInboxException extends RuntimeException {

    public InvalidInboxException(String message) {
        super(message);
    }
}
