package net.yasseee.library.events.api

import kotlin.time.Clock
import kotlin.uuid.Uuid
fun interface Event {

    fun timestamp() = Clock.System.now()

    fun eventId() = Uuid.random().toString()

    fun defaultMessage(): String

}