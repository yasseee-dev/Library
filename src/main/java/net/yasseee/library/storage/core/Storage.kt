package net.yasseee.library.storage.core

import okio.FileSystem
import okio.Path
import kotlin.collections.iterator

interface Storage<T> {

    fun resolve(path: Path, id: String): Path {
        return StorageUtils.resolve(path, id)
    }

    fun path(): Path
    fun system(): FileSystem

    /**
     * Loads and deserializes the value associated with the given key.
     *
     * @param key the unique key of the entry to load
     * @return the deserialized value of type `T`
     * @throws StorageException if an error occurs while reading or deserializing the entry
     */
    fun load(key: String): T?
    fun loadAll(): List<T?> {
        val objects = ArrayList<T>()
        for(key in getKeys()) {
            val t = load(key) ?: continue
            objects.add(t)
        }
        return objects
    }

    /**
     * Persists a value of type `T` under an explicit key.
     *
     * @param key the unique key used to identify the stored entry
     * @param value the object to save
     * @throws okio.IOException if an error occurs while writing to storage
     */
    fun save(key: String, value: T)
    fun save(entry: Map.Entry<*, T>) {
        save(entry.key.toString(), entry.value)
    }
    fun saveAll(entries: Map<*, T>) {
        for(entry in entries) {
            save(entry)
        }
    }

    /**
     * Gets all the keys of the values stored in the  `Storage`'s directory.
     * @return a `List` of the saved file's keys.
     * @throws okio.IOException if an error occurs while reading the entries.
     */
    fun getKeys(): List<String> = system().list(path()).stream()
        .filter {
            system().metadataOrNull(path())?.isRegularFile == true
        }
        .map(Path::name)
        .filter { name -> name.endsWith(".json") }
        .map { name -> name.substring(0, name.length - 5) }
        .toList()

    /**
     * Checks whether an entry exists for the given key.
     *
     * @param key the unique key to check
     * @return `true` if the entry exists, `false` otherwise
     */
    fun exist(key: String): Boolean {
        val file = StorageUtils.resolve(path(), key)
        return system().exists(file)
    }

    /**
     * Deletes a stored entry if exists for the given key.
     *
     * @param key the identifier to check
     * @throws okio.IOException if an error occurs while reading the entry
     */
    fun delete(key: String) {
        val file = StorageUtils.resolve(path(), key)
        system().delete(file)
    }

    /**
     * Deletes all stored entries.
     * @throws okio.IOException if an error occurs while reading the entry
     */
    fun deleteAll() {
        for(key in getKeys()) {
            delete(key)
        }
    }
}