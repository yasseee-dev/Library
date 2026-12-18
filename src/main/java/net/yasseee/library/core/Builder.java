package net.yasseee.library.core;

/**
 * Defines a contract for building objects of type {@code T}.
 * @param <T> the type of object being built.
 */
public interface Builder<T> {

    /**
     * @return the built object of type {@code T}
     */
    T build();

}
