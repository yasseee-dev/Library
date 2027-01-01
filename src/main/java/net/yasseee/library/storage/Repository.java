package net.yasseee.library.storage;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import net.yasseee.library.core.Identifiable;
import net.yasseee.library.storage.adapters.Adapter;
import net.yasseee.library.storage.core.Storage;
import net.yasseee.library.storage.core.StorageBuilder;
import okio.FileSystem;
import okio.Path;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.lang.reflect.Type;

import static net.yasseee.library.storage.core.StorageUtils.*;

/**
 * Manages JSON-based persistence for entities of type {@code T} using Moshi
 * and custom {@link Adapter} implementations.
 *
 * @param <T> the type of objects stored by this repository
 */
public class Repository<T> implements Storage<T> {

    protected final Path path;
    @Override
    public @NotNull Path path() {
        return path;
    }
    @Override
    public @NotNull FileSystem system() { return FileSystem.SYSTEM; }

    protected final Type type;
    protected final JsonAdapter<T> adapter;

    public Repository(String directory, Class<T> type, Adapter<?>... adapters) {
        this(directory, type, (Object[]) adapters);
    }
    protected Repository(String directory, Type type, Object... adapters) {
        this.path = createDir(directory);
        this.type = type;
        Moshi.Builder builder = new Moshi.Builder();
        resolveAdapters(builder, adapters);
        this.adapter = builder.build().adapter(type);
    }

    protected Repository(Path path, Type type, Moshi.Builder builder) {
        this.path = path;
        this.type = type;
        this.adapter = builder.build().adapter(type);
    }

    @Override
    public void save(@NotNull String id, @NotNull T object) {
        String json = adapter.indent(" ").toJson(object);
        Path file = resolve(path, id);
        StorageFile.writeString(file, json);
    }

    /**
     * Persists a {@link Identifiable} entity using its own unique identifier.
     *
     * @param identifiable the entity to save
     * @throws IOException if an error occurs while writing to storage
     */
    public final <I extends Identifiable<?>> void save(@NotNull I identifiable) throws IOException {
        @SuppressWarnings("unchecked")
        Class<T> type = (Class<T>) this.type;
        if (!type.isInstance(identifiable)) {
            throw new IllegalArgumentException("Expected type " + type.getName() + " but got " + identifiable.getClass().getName());
        }
        T object = type.cast(identifiable);
        save(identifiable.id().toString(), object);
    }

    @Override
    public T load(@NotNull String id) {
        Path file = resolve(path, id);
        if(!StorageFile.exists(file)) return null;
        String json = StorageFile.readString(file);
        T value = null;
        try {
            value = adapter.fromJson(json);
        } catch (Exception _) {}
        return value;
    }

    public static class Builder extends StorageBuilder<Builder> {

        public <R> Repository<R> build() {
            validate();
            return new Repository<>(path, type, builder);
        }

    }
}