package net.yasseee.library.events.api;

import java.time.Instant;
import java.util.UUID;

public interface Event {

    default Instant timeStamp() {
        return Instant.now();
    }

    String defaultMessage();

    default UUID eventId() {
        return UUID.randomUUID();
    }


}
