package net.yasseee.library.storage;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import com.squareup.moshi.Types;
import net.yasseee.library.security.AES;
import net.yasseee.library.storage.adapters.Adapter;
import net.yasseee.library.security.Integrity;
import net.yasseee.library.storage.core.Storage;
import net.yasseee.library.storage.core.StorageBuilder;
import net.yasseee.library.storage.core.TamperedDataException;
import okio.FileSystem;
import okio.Path;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

import static net.yasseee.library.storage.core.StorageUtils.*;

public class SecureRepository<T> implements Storage<T> {

    public record Signed<T>(T payload, String signature) {}

    @Override
    public Path path() {
        return repository.path;
    }

    @Override
    public @NotNull FileSystem system() { return FileSystem.SYSTEM; }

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
        this(Path.get(directory), type, builder, key);
    }

    @Override
    public T load(String key) {
        Signed<T> signed = repository.load(key);
        if (signed == null) return null;
        if (signed.payload() == null || signed.signature() == null
                || !integrity.verify(serialize(key, signed.payload()), signed.signature())) {
            throw new TamperedDataException("JSON's data is corrupted");
        }
        return signed.payload();
    }

    @Override
    public void save(@NotNull String key, @NotNull T object) {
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
        public Builder setKey(AES.Key key) {
            this.key = key.bytes();
            return this;
        }

        public <R> SecureRepository<R> build() {
            validate();
            if(key == null) throw new IllegalArgumentException("Key cannot be null");
            return new SecureRepository<>(path, type, builder, key);
        }
    }

}
