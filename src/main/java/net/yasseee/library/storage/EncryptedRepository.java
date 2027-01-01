package net.yasseee.library.storage;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import net.yasseee.library.enc.EncryptedFileSystem;
import net.yasseee.library.security.AES;
import net.yasseee.library.storage.adapters.Adapter;
import net.yasseee.library.storage.core.Storage;
import net.yasseee.library.storage.core.StorageBuilder;
import net.yasseee.library.storage.core.StorageUtils;
import net.yasseee.library.storage.core.TamperedDataException;
import okio.FileSystem;
import okio.Path;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;

public class EncryptedRepository<T> implements Storage<T> {

    @Override
    public @NotNull Path path() {
        return path;
    }
    @Override
    public @NotNull FileSystem system() { return system; }

    private final Path path;
    private final JsonAdapter<T> adapter;

    private final EncryptedFileSystem system;

    private EncryptedRepository(Path path, Type type, Moshi.Builder builder, AES.Key key) {
        Repository<T> repository = new Repository<>(path, type, builder);
        this.path = repository.path;
        this.adapter = repository.adapter;
        system = new EncryptedFileSystem(key, FileSystem.SYSTEM);
    }
    public EncryptedRepository(String directory, Class<T> type, AES.Key key, Adapter<?>... adapters) {
        Moshi.Builder builder = new Moshi.Builder();
        StorageUtils.resolveAdapters(builder, adapters);
        this(Path.get(directory), type, builder, key);
    }

    @Override
    public T load(@NotNull String key) {
        Path file = resolve(path, key);
        if(!StorageFile.exists(file)) return null;
        try {
            String json = StorageFile.readString(file, system);
            return adapter.fromJson(json);
        } catch (Exception e) {
            throw new TamperedDataException("JSON's data is corrupted or invalid AES.Key");
        }
    }

    @Override
    public void save(@NotNull String key, @NotNull T object) {
        String json = adapter.toJson(object);
        Path file = resolve(path, key);
        StorageFile.writeString(file, json, system);
    }

    public static class Builder extends StorageBuilder<Builder> {

        private AES.Key key;

        public Builder setKey(AES.Key key) {
            this.key = key;
            return this;
        }
        public Builder setKey(byte[] key) {
            if(key == null || (key.length != 16 && key.length != 24 && key.length != 32))
                throw new IllegalArgumentException("Invalid byte array for AesKey");
            return setKey(AES.resolveKey(key));
        }

        public <R> EncryptedRepository<R> build() {
            validate();
            if(key == null) throw new IllegalArgumentException("Key cannot be null");
            return new EncryptedRepository<>(path, type, builder, key);
        }

    }

    @Override
    public @NotNull Path resolve(Path path, String id) {
        Path resolved = path.resolve(id + ".yenc").normalized();
        if(!StorageFile.startsWith(resolved, path)) {
            throw new IllegalArgumentException("Invalid key: " + id);
        }
        return resolved;
    }

}
