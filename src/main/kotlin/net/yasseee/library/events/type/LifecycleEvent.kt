package net.yasseee.library.events.type

import net.yasseee.library.events.api.Event
import kotlin.time.Instant

class LifecycleEvent(cycle: Lifecycle, message: String, occurredOn: Instant): Event {
    override fun defaultMessage() = "The life cycle of some process has changed."

    enum class Lifecycle {
        CREATED, INITIALIZED, DISPOSED, SHUTDOWN
    }
}