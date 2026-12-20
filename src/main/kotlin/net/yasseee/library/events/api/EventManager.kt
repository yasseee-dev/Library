package net.yasseee.library.events.api

import kotlin.reflect.KClass

class EventManager() {

    companion object Manager {
        val MANAGER = EventManager()
    }

    private var listeners :
            MutableMap<KClass<out Event>, MutableList<EventListener<*>>> = mutableMapOf()


    fun <E: Event> subscribe(event: KClass<E>, listener: EventListener<E>) {
        listeners.getOrPut(event) {
            mutableListOf()
        }.add(listener)
    }

    fun <E: Event> unsubscribe(event: KClass<E>, listener: EventListener<E>) {
        listeners[event]?.remove(listener)
    }

    fun fire(event: Event) {
        var snapshot = listeners[event::class]?.toList()
        for(listener in snapshot!!) {
            dispatch(event::class, listener, event)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun dispatch(
        rawEventClass: KClass<*>,
        rawListener: EventListener<*>,
        event: Event
    ) {
        try {
            if(!rawEventClass.isInstance(event)) return

            val typedListener = rawListener as EventListener<Event>

            typedListener.onEvent(event)
        } catch (_: Exception) {}
    }
}