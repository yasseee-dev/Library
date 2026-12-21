package net.yasseee.library.core

import kotlin.time.Instant

/**
 * Defines the contract for a class that saves some [Instant]
 */
fun interface Timestamped {

    /**
     * @return the [Instant] of the object.
     */
    fun getTimestamp(): Instant
}