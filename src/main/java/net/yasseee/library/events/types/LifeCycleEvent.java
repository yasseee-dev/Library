package net.yasseee.library.events.types;

import net.yasseee.library.events.api.Event;

import java.time.Instant;

public record LifeCycleEvent(LifeCycle cycle, String message, Instant occurredOn) implements Event {

    public enum LifeCycle {
        CREATED, INITIALIZED, DISPOSED, SHUTDOWN
    }

    @Override
    public String defaultMessage() {
        return "The life cycle of some process has changed.";
    }
}
