package net.yasseee.library.storage.adapters.identifier;

import com.squareup.moshi.FromJson;
import com.squareup.moshi.ToJson;
import net.yasseee.library.storage.adapters.Adapter;

import java.util.UUID;

public class UuidAdapter implements Adapter<UUID> {

    @Override @ToJson
    public String toJson(UUID value) {
        return value != null ? value.toString() : null;
    }

    @Override @FromJson
    public UUID fromJson(String value) {
        return value != null ? UUID.fromString(value) : null;
    }
}
