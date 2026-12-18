package net.yasseee.library.storage;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import net.yasseee.library.storage.adapters.Adapter;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import javax.crypto.AEADBadTagException;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import static net.yasseee.library.security.Encryption.AES.*;

public class EncryptedRepository<T> implements Storage<T> {

    @Override
    public Path getPath() {
        return path;
    }

    private final Path path;
    private final JsonAdapter<T> adapter;

    private final SecretKey secretKey;

    private EncryptedRepository(Path path, Type type, Moshi.Builder builder, SecretKey key) {
        Repository<T> repository = new Repository<>(path, type, builder);
        this.path = repository.path;
        this.adapter = repository.adapter;
        this.secretKey = key;
    }
    public EncryptedRepository(String directory, Class<T> type, SecretKey key, Adapter<?>... adapters) {
        Moshi.Builder builder = new Moshi.Builder();
        StorageUtils.resolveAdapters(builder, adapters);
        this(Paths.get(directory), type, builder, key);
    }

    @Override
    public Optional<T> load(String key) throws Exception {
        Path file = resolve(path, key);
        if(!Files.exists(file)) return Optional.empty();
        try {
            String json = decrypt(Files.readString(file), secretKey);
            return Optional.ofNullable(adapter.fromJson(json));
        } catch (AEADBadTagException e) {
            throw new TamperedDataException("JSON's data is corrupted or invalid SecretKey");
        }
    }

    @Override
    public void save(@NotNull String key, @NonNull T object) throws Exception {
        String json = adapter.toJson(object);
        json = encrypt(json, secretKey);
        Path file = resolve(path, key);
        Files.writeString(file, json);
    }

    public static class Builder extends StorageBuilder<Builder> {

        private SecretKey key;

        public Builder setKey(SecretKey key) {
            this.key = key;
            return this;
        }
        public Builder setKey(byte[] key) {
            if(key == null || (key.length != 16 && key.length != 24 && key.length != 32))
                throw new IllegalArgumentException("Invalid byte array for SecretKey");
            return setKey(new SecretKeySpec(key, "AES"));
        }

        public <R> EncryptedRepository<R> build() {
            validate();
            if(key == null) throw new IllegalArgumentException("Key cannot be null");
            return new EncryptedRepository<>(path, type, builder, key);
        }

    }

    public static Path resolve(Path path, String id) {
        Path resolved = path.resolve(id + ".enc").normalize();
        if(!resolved.startsWith(path.normalize())) {
            throw new IllegalArgumentException("Invalid key: " + id);
        }
        return resolved;
    }
}
