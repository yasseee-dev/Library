package net.yasseee.library.events.types;

import net.yasseee.library.events.api.Event;

public record ErrorEvent(Throwable cause, String message) implements Event {
    @Override
    public String defaultMessage() {
        return "An error has occurred!";
    }
}
