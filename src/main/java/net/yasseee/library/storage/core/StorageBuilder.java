package net.yasseee.library.storage.core;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import com.squareup.moshi.Types;
import okio.Path;

import java.lang.reflect.Type;

import static net.yasseee.library.storage.core.StorageUtils.*;

public abstract class StorageBuilder<B extends StorageBuilder<B>> {

    protected Path path;
    protected Type type;
    protected Moshi.Builder builder = new Moshi.Builder();

    public StorageBuilder() {
    }

    @SuppressWarnings("unchecked")
    public B self() {
        return (B) this;
    }

    public B setDirectory(String directory) {
        this.path = createDir(directory);
        return self();
    }
    public B setPath(Path path) {
        this.path = path;
        return self();
    }

    public B setType(Type type) {
        this.type = type;
        return self();
    }
    public B setParameterizedType(Class<?> rawType, Type... typeArgs) {
        this.type = Types.newParameterizedType(rawType, typeArgs);
        return self();
    }

    public B addAdapter(Object adapter) {
        resolveAdapters(builder, new Object[]{adapter});
        return self();
    }
    public <V> B addAdapter(JsonAdapter<V> adapter) {
        builder.add(type, adapter);
        return self();
    }
    public B addFactory(JsonAdapter.Factory factory) {
        builder.add(factory);
        return self();
    }

    public B setMoshi(Moshi moshi) {
        builder = moshi.newBuilder();
        return self();
    }

    protected void validate() {
        if(path == null || type == null) {
            throw new IllegalArgumentException("Path and type must not be null.");
        }
    }

    public abstract <R> Storage<R> build();

}
