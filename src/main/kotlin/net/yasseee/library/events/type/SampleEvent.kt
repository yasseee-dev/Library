package net.yasseee.library.events.type

import net.yasseee.library.core.Result
import net.yasseee.library.events.api.Event

class SampleEvent(val result: Result): Event {

    override fun defaultMessage() = "This is a sample event"

}
