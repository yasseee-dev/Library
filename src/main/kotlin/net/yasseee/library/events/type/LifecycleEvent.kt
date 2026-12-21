package net.yasseee.library.events.type

import net.yasseee.library.core.Timestamped
import net.yasseee.library.events.api.Event
import kotlin.time.Instant

class LifecycleEvent(val cycle: Lifecycle, val message: String, val occurredOn: Instant):
    Event, Timestamped {
    override fun defaultMessage() = "The life cycle of some process has changed."
    override fun getTimestamp() = occurredOn

    enum class Lifecycle {
        CREATED, INITIALIZED, DISPOSED, SHUTDOWN
    }
}