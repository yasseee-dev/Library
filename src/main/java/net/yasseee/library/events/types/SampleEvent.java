package net.yasseee.library.events.types;

import net.yasseee.library.core.Result;
import net.yasseee.library.events.api.Event;

public record SampleEvent(Result result) implements Event {
    @Override
    public String defaultMessage() {
        return "This is a sample event.";
    }
}
