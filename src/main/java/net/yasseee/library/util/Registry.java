package net.yasseee.library.util;

import com.squareup.moshi.*;
import org.jspecify.annotations.NonNull;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

public class Registry<T> implements Iterable<T> {

    public Map<String, T> byId = new LinkedHashMap<>();
    public transient Map<T, String> byValue = new LinkedHashMap<>();

    private boolean frozen = false;
    public boolean isFrozen() {return frozen;}

    public Registry() {}

    public <V extends T> V register(String id, V value) {
        if(frozen) {
            throw new IllegalStateException("Registry is frozen: " + id);
        }
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(value, "value must not be null");
        if(byId.containsKey(id)) {
            throw new IllegalArgumentException("Id duplicated: " + id);
        }
        if(byValue.containsKey(value)) {
            throw new IllegalArgumentException("Value duplicated: " + value);
        }
        byId.put(id, value);
        byValue.put(value, id);
        return value;
    }

    public Optional<T> get(String id) {
        return Optional.ofNullable(byId.get(id));
    }

    public Optional<String> getId(T value) {
        return Optional.ofNullable(byValue.get(value));
    }

    public void freeze() {
        frozen = true;
    }

    @Override
    public @NonNull Iterator<T> iterator() {
        return Collections.unmodifiableCollection(byValue.keySet()).iterator();
    }

    public static class Factory implements JsonAdapter.Factory {

        @Override
        public JsonAdapter<?> create(
                Type type, Set<? extends Annotation> annotations, Moshi moshi) {
            if(!annotations.isEmpty() ||
                    Types.getRawType(type) != Registry.class) {
                return null;
            }

            JsonAdapter<Registry<Object>> delegate =
                    moshi.nextAdapter(this, type, annotations);

            return new JsonAdapter<Registry<Object>>() {

                @Override @FromJson
                public Registry<Object> fromJson(JsonReader reader) throws IOException {
                    Registry<Object> registry = delegate.fromJson(reader);

                    if(registry == null) return null;
                    if(registry.byId.isEmpty()) return registry;

                    registry.byValue = registry.byId.entrySet().stream()
                            .collect(Collectors.toMap(
                                    Map.Entry::getValue, Map.Entry::getKey,
                                    (existing, replacement) -> existing,
                                    LinkedHashMap::new
                            ));
                    return registry;
                }

                @Override @ToJson
                public void toJson(JsonWriter writer, Registry<Object> objects) throws IOException {
                    delegate.toJson(writer, objects);
                }
            };
        }
    }
}
