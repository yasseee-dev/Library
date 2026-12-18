package net.yasseee.library.events.api;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;

import java.util.List;

public class EventManager {

    public static final EventManager MANAGER = new EventManager();

    private final Multimap<Class<?>, EventListener<?>>
            listeners = ArrayListMultimap.create();

    public EventManager() {}

    public <E extends Event> void subscribe(
            Class<E> eventClass,    EventListener<E> listener) {
        this.listeners.put(eventClass, listener);
    }

    public <E extends Event> void unsubscribe(
            Class<E> eventClass,    EventListener<E> listener) {
        this.listeners.remove(eventClass, listener);
    }

    public void fire(Event event) {
        if(event == null) {
            return;
        }
        var snapshot = List.copyOf(this.listeners.get(event.getClass()));
        for(EventListener<?> listener : snapshot) {
            dispatch(event.getClass(), listener, event);
        }
    }

    @SuppressWarnings("unchecked")
    private <E extends Event> void dispatch(
            Class<?> rawEventClass,
            EventListener<?> rawListener,
            Event event)
    {
        try {
            Class<E> eventClass = (Class<E>) rawEventClass;
            EventListener<E> listener = (EventListener<E>) rawListener;
            E typedEvent = eventClass.cast(event);
            listener.onEvent(typedEvent);
        } catch (Exception e) {
            return;
        }
    }
}
