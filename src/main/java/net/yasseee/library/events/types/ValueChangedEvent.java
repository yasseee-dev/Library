package net.yasseee.library.events.types;

import net.yasseee.library.events.api.Event;

public record ValueChangedEvent<T>(T oldValue, T newValue, String message) implements Event {
    @Override
    public String defaultMessage() {
        return "A value has changed.";
    }
}
