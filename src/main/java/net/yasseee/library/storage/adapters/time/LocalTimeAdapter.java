package net.yasseee.library.storage.adapters.time;

import com.squareup.moshi.FromJson;
import com.squareup.moshi.ToJson;
import net.yasseee.library.storage.adapters.Adapter;

import java.time.LocalTime;

public class LocalTimeAdapter implements Adapter<LocalTime> {

    @Override @ToJson
    public String toJson(LocalTime value) {
        return value != null ? value.toString() : null;
    }

    @Override @FromJson
    public LocalTime fromJson(String value) {
        return value != null ? LocalTime.parse(value) : null;
    }
}
