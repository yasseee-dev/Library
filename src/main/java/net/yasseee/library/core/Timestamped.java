package net.yasseee.library.core;

import java.time.Instant;

/**
 * Defines the contract for a class that saves some {@link Instant}
 */
@FunctionalInterface
public interface Timestamped {

    /**
     *
     * @return the {@link Instant} of the object.
     */
    Instant getTimestamp();

}
