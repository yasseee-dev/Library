package net.yasseee.library.events.type

import net.yasseee.library.events.api.Event

class LogEvent(val type: Type, val message: String): Event {
    override fun defaultMessage() = "Default log event"

    enum class Type {
        INFO, WARN, ERROR
    }
}