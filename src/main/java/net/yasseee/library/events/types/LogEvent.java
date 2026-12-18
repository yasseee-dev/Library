package net.yasseee.library.events.types;

import net.yasseee.library.events.api.Event;

import java.time.Instant;

public record LogEvent(Type type, String message, Instant stamp) implements Event {

    public enum Type {
        INFO, WARN, ERROR
    }

    @Override
    public String defaultMessage() {
        return "Default log event.";
    }
}
