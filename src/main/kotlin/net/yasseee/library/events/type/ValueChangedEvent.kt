package net.yasseee.library.events.type

import net.yasseee.library.events.api.Event

class ValueChangedEvent<V>(val oldValue: V, val newValue: V, message: String): Event {
    override fun defaultMessage() = "A value has changed"
}