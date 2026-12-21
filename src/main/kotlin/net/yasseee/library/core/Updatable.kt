package net.yasseee.library.core
/**
 * Defines the contract of a class that implements some behavior when its updated.
 */
fun interface Updatable {

    /**
     * Defines the logic of update.
     */
    fun onUpdate()

}