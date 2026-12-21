package net.yasseee.library.events.type

import net.yasseee.library.events.api.Event

class ErrorEvent(val cause: Throwable, val message: String): Event {
    override fun defaultMessage() = "An error has occurred!"
}