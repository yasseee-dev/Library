package net.yasseee.library.events.api;

@FunctionalInterface
public interface EventListener<E extends Event> {

    public void onEvent(E event);

}
