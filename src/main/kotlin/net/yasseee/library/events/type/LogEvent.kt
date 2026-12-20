package net.yasseee.library.events.type

import net.yasseee.library.events.api.Event

class LogEvent(): Event {
    override fun defaultMessage() = "Default log event"

    enum class Type {
        INFO, WARN, ERROR
    }
}