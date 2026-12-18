package net.yasseee.library.storage.adapters;

import com.squareup.moshi.FromJson;
import com.squareup.moshi.ToJson;
import net.yasseee.library.storage.Repository;

/**
 * Defines a contract for converting values of type {@code T} to and from a
 * JSON-compatible representation in a {@link Repository}.
 * 
 *
 * @param <T> the target type handled by this adapter
 */
public interface Adapter<T> {

    /**
     * Converts the given value into its serialized representation.
     *
     * @param value the value to serialize
     * @return the serialized representation of {@code value}
     */
    @ToJson
    String toJson(T value);

    /**
     * Parses the serialized representation back into an instance of {@code T}.
     *
     * @param json the serialized representation to deserialize
     * @return the deserialized instance of {@code T}
     */
    @FromJson
    T fromJson(String json);
}
