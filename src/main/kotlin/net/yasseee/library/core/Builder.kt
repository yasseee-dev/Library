package net.yasseee.library.core

/**
 * Defines a contract for building objects of type [T].
 *
 * <[T]> the type of object being built.
 */
interface Builder<T> {
    /**
     * @return the built object of type [T]
     */
    fun build(): T
}