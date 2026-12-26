package net.yasseee.library.storage;

import okio.Path;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static net.yasseee.library.storage.StorageUtils.*;

public interface Storage<T> {

    default Path resolve(Path path, String id) {
        return StorageUtils.resolve(path, id);
    }

    Path getPath();

    /**
     * Loads and deserializes the value associated with the given key.
     *
     * @param key the unique key of the entry to load
     * @return the deserialized value of type {@code T}
     * @throws StorageException if an error occurs while reading or deserializing the entry
     */
    Optional<T> load(String key) throws Exception;
    /**
     * Loads and deserializes all values stored in the {@link Repository}'s directory.
     * @return a {@link List} of the deserialized values of type {@code T}
     * @throws IOException if an error occurs while reading or deserializing the entries.
     */
    default List<T> loadAll() throws IOException {
        List<T> allObjects = new ArrayList<>();
        for (String key : getKeys()) {
            try {
                load(key).ifPresent(allObjects::add);
            } catch (Exception _) {}
        }
        return allObjects;
    }

    /**
     * Persists a value of type {@code T} under an explicit key.
     *
     * @param object the object to save
     * @param key the unique key used to identify the stored entry
     * @throws Exception if an error occurs while writing to storage
     */
    void save(@NotNull String key, @NotNull T object) throws Exception;
    default void saveAll(@NotNull Map<?, T> objects) throws Exception {
        for(var entry : objects.entrySet()) {
            save(entry.getKey().toString(), entry.getValue());
        }
    }

    /**
     * Gets all the keys of the values stored in the {@link Storage}'s directory.
     * @return a {@link List} of the saved file's keys.
     * @throws IOException if an error occurs while reading the entries.
     */
    default List<String> getKeys() throws IOException {
            return StorageFile.list(getPath()).stream()
                    .filter(StorageFile::isFile)
                    .map(Path::name)
                    .filter(name -> name.endsWith(".json"))
                    .map(name -> name.substring(0, name.length() - 5))
                    .toList();
    }

    /**
     * Checks whether an entry exists for the given key.
     *
     * @param id the unique key to check
     * @return {@code true} if the entry exists, {@code false} otherwise
     */
    default boolean exists(@NotNull String id) {
        Path file = resolve(getPath(), id);
        return StorageFile.exists(file);
    }

    /**
     * Deletes a stored entry if exists for the given key.
     *
     * @param id the identifier to check
     * @throws StorageException if file doesn't exist
     * @throws IOException if an error occurs while reading the entry
     */
    default void delete(@NotNull String id) throws StorageException, IOException {

        Path file = resolve(getPath(), id);
        if(!StorageFile.exists(file)) {
            throw new StorageException("Entry with name " + id + " wasn't found.");
        }
        StorageFile.delete(file);
    }
    /**
     * Deletes all stored entries.
     * @throws StorageException if file doesn't exist
     * @throws IOException if an error occurs while reading the entry
     */
    default void deleteAll() throws StorageException, IOException {
        for(String key : getKeys()) {
            delete(key);
        }
    }
}
