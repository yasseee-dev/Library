package net.yasseee.library.core;

/**
 * Defines a contract for a class easily identifiable.
 * @param <T> the type of id.
 */
@FunctionalInterface
public interface Identifiable<T> {

    /**
     *
     * @return the id of the object.
     */
    T id();

}
