package net.yasseee.library.storage.adapters.time;

import com.squareup.moshi.FromJson;
import com.squareup.moshi.ToJson;
import net.yasseee.library.storage.adapters.Adapter;

import java.time.LocalDateTime;

public class LocalDateTimeAdapter implements Adapter<LocalDateTime> {

    @Override @ToJson
    public String toJson(LocalDateTime value) {
        return value != null ? value.toString() : "";
    }

    @Override @FromJson
    public LocalDateTime fromJson(String value) {
        return value != null ? LocalDateTime.parse(value) : null;
    }
}
