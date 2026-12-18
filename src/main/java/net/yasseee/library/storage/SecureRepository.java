package net.yasseee.library.storage;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import com.squareup.moshi.Types;
import net.yasseee.library.storage.adapters.Adapter;
import net.yasseee.library.security.Integrity;
import org.jetbrains.annotations.NotNull;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import static net.yasseee.library.storage.StorageUtils.*;

public class SecureRepository<T> implements Storage<T> {

    public record Signed<T>(T payload, String signature) {}

    @Override
    public Path getPath() {
        return repository.path;
    }

    private final Repository<Signed<T>> repository;
    private final JsonAdapter<T> adapter;
    private final Integrity integrity;

    private SecureRepository(Path path, Type type, Moshi.Builder builder, byte[] key) {
        ParameterizedType signedType =
                Types.newParameterizedTypeWithOwner(
                        SecureRepository.class, Signed.class, type);
        repository = new Repository.Builder()
                .setPath(path)
                .setType(signedType)
                .build();
        adapter = builder.build().adapter(type);
        this.integrity = new Integrity(key);
    }
    public SecureRepository(String directory, Class<T> type, byte[] key, Adapter<?>... adapters) {
        Moshi.Builder builder = new Moshi.Builder();
        resolveAdapters(builder, adapters);
        this(Paths.get(directory), type, builder, key);
    }

    @Override
    public Optional<T> load(String key) throws IOException {
        Signed<T> signed = repository.load(key).orElse(null);
        if (signed == null) return Optional.empty();
        if (signed.payload() == null || signed.signature() == null
                || !integrity.verify(serialize(key, signed.payload()), signed.signature())) {
            throw new TamperedDataException("JSON's data is corrupted");
        }
        return Optional.of(signed.payload());
    }

    @Override
    public void save(@NotNull String key, @NotNull T object) throws IOException {
        String sign = integrity.sign(serialize(key, object));
        Signed<T> signed = new Signed<>(object, sign);
        repository.save(key, signed);
    }

    private String serialize(String key, T data) {
        return key.length() + ":" + key + adapter.toJson(data);
    }

    public static class Builder extends StorageBuilder<Builder> {

        private byte[] key;

        public Builder setKey(byte[] key) {
            this.key = key;
            return this;
        }
        public Builder setKey(SecretKey key) {
            this.key = key.getEncoded();
            return this;
        }

        public <R> SecureRepository<R> build() {
            validate();
            if(key == null) throw new IllegalArgumentException("Key cannot be null");
            return new SecureRepository<>(path, type, builder, key);
        }
    }

}
