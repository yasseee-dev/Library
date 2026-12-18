package net.yasseee.library.storage.adapters.time;

import com.squareup.moshi.FromJson;
import com.squareup.moshi.ToJson;
import net.yasseee.library.storage.adapters.Adapter;

import java.time.Duration;

public class DurationAdapter implements Adapter<Duration> {

    @Override @ToJson
    public String toJson(Duration value) {
        return value != null ? value.abs().toString() : null;
    }

    @Override @FromJson
    public Duration fromJson(String value) {
        return value != null ? Duration.parse(value) : null;
    }
}
