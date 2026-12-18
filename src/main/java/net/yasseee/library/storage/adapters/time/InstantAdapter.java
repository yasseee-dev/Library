package net.yasseee.library.storage.adapters.time;

import com.squareup.moshi.FromJson;
import com.squareup.moshi.ToJson;
import net.yasseee.library.storage.adapters.Adapter;

import java.time.Instant;

public class InstantAdapter implements Adapter<Instant> {

    @Override @ToJson
    public String toJson(Instant value) {
        return value != null ? value.toString() : null;
    }

    @Override @FromJson
    public Instant fromJson(String value) {
        return value != null ? Instant.parse(value) : null;
    }
}
