package net.yasseee.library.storage;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import com.squareup.moshi.Types;
import net.yasseee.library.core.Identifiable;
import net.yasseee.library.storage.adapters.Adapter;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static net.yasseee.library.storage.StorageUtils.*;

/**
 * Manages JSON-based persistence for entities of type {@code T} using Moshi
 * and custom {@link Adapter} implementations.
 *
 * @param <T> the type of objects stored by this repository
 */
public class Repository<T> implements Storage<T> {

    protected final Path path;
    @Override
    public Path getPath() {
        return path;
    }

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
    public void save(@NotNull String id, @NotNull T object) throws IOException {
        String json = adapter.indent(" ").toJson(object);
        Path file = resolve(path, id);
        Files.writeString(file, json);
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
    public Optional<T> load(@NotNull String id) throws IOException {
        Path file = resolve(path, id);
        if(!Files.exists(file)) return Optional.empty();
        String json = Files.readString(file);
        return Optional.ofNullable(adapter.fromJson(json));
    }

    public static class Builder extends StorageBuilder<Builder> {

        public <R> Repository<R> build() {
            validate();
            return new Repository<>(path, type, builder);
        }

    }
}
