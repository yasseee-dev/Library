package net.yasseee.library.storage

import net.yasseee.library.cli.*
import kotlin.jvm.optionals.getOrElse

class Repo() {

    private val repository = Repository<String>("data", String::class.java)

    /**
     * Stores the given string value under the specified key.
     *
     * @param key   the identifier associated with the value
     * @param value the string value to persist
     */
    fun save(key: String, value: String) {
        try {
            repository.save(key, value)
        } catch (e: Exception) {
            error("Couldn't save your value, try later: ${e.message}")
        }
    }

    /**
     * Loads the string value associated with the given key, or returns
     * {@code ""} if it cannot be found or read.
     *
     * @param key the identifier associated with the value
     * @return the stored string value, or {@code null} on failure
     */
    fun load(key: String): String {
        try {
            val payload: String = repository.load(key).getOrElse {
                throw IllegalArgumentException()
            }
            success("Successfully loaded $key.json")
            return payload
        } catch (e: Exception) {
            error("File with name $key doesn't exist")
            return ""
        }
    }

    /**
     * Checks whether a stored entry exists for the given key.
     *
     * @param key the identifier to check
     * @return `true` if an entry exists for {@code key}, {@code false} otherwise
     */
    fun exists(key: String) = repository.exists(key)

    /**
     * Deletes a stored entry if exists for the given key.
     *
     * @param key the identifier to check
     */
    fun delete(key: String) {
        try {
            repository.delete(key)
            success("Successfully deleted $key.json")
        } catch(e: Exception) {
            error("File with name $key doesn't exist: ${e.message}")
        }
    }

}