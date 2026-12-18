package net.yasseee.library.storage;

import static net.yasseee.library.cli.StylizedTerminal.*;

/**
 * Provides a simplified, beginner-friendly facade over a {@link Repository}
 * of strings without requiring callers to handle checked exceptions.
 */
public class Repo {

    private final Repository<String> repository;

    public Repo() {
        repository = new Repository<>("data", String.class);
    }

    /**
     * Stores the given string value under the specified key.
     *
     * @param key   the identifier associated with the value
     * @param value the string value to persist
     */
    public void save(String key, String value) {
        try {
            repository.save(value, key);
            success("Successfully saved.");
        } catch (Exception e) {
            error("Couldn't save your value, try again later: " + e.getMessage());
        }
    }

    /**
     * Loads the string value associated with the given key, or returns
     * {@code ""} if it cannot be found or read.
     *
     * @param key the identifier associated with the value
     * @return the stored string value, or {@code null} on failure
     */
    public String load(String key) {
        try {
            String load = repository.load(key).orElse(null);
            success("Successfully loaded");
            return load;
        } catch (Exception e) {
            error("File with name " + key + " doesn't exist: " + e.getMessage());
            return "";
        }
    }

    /**
     * Checks whether a stored entry exists for the given key.
     *
     * @param key the identifier to check
     * @return {@code true} if an entry exists for {@code key}, {@code false} otherwise
     */
    public boolean exists(String key) {
        return repository.exists(key);
    }

    /**
     * Deletes a stored entry if exists for the given key.
     *
     * @param key the identifier to check
     */
    public void delete(String key) {
        try {
            repository.delete(key);
            success("Successfully deleted.");
        } catch (Exception e) {
            error("File with name " + key + " doesn't exist: " + e.getMessage());
        }
    }

}
