package io.github.barakes.neighbors.reminder;

import java.net.URI;
import java.util.Map;

/** Sends one encrypted push to a push service. An interface so the tests can see what would be sent. */
public interface PushTransport {

    /** @return the push service's HTTP status, or -1 when it couldn't be reached */
    int send(URI endpoint, Map<String, String> headers, byte[] body);
}
