package net.yasseee.library.core

/**
 * Defines a contract for a class easily identifiable.
 *
 * <[I]> the type of id.
 */
fun interface Identifiable<I> {
    /**
     * @return the id of the object.
     */
    fun id(): I

}