package net.yasseee.library.storage;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import net.yasseee.library.security.AES;
import net.yasseee.library.storage.adapters.Adapter;
import net.yasseee.library.storage.encrypted.WholeEncryptedFileSystem;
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
    public @NotNull FileSystem system() { return FileSystem.SYSTEM; }

    private final Path path;
    private final JsonAdapter<T> adapter;

    private final FileSystem system;

    private EncryptedRepository(Path path, Type type, Moshi.Builder builder, AES.Key key) {
        Repository<T> repository = new Repository<>(path, type, builder);
        this.path = repository.path;
        this.adapter = repository.adapter;
        system = new WholeEncryptedFileSystem(key, FileSystem.SYSTEM);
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
            //String json = AES.decrypt(StorageFile.readString(file), secretKey);
            String json = StorageFile.readString(file, system);
            return adapter.fromJson(json);
        } catch (Exception e) {
            throw new TamperedDataException("JSON's data is corrupted or invalid AesKey");
        }
    }

    @Override
    public void save(@NotNull String key, @NotNull T object) {
        String json = adapter.toJson(object);
        //json = AES.encrypt(json, secretKey);
        Path file = resolve(path, key);
        //StorageFile.writeString(file, json);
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
        Path resolved = path.resolve(id + ".enc").normalized();
        if(!StorageFile.startsWith(resolved, path)) {
            throw new IllegalArgumentException("Invalid key: " + id);
        }
        return resolved;
    }

}
