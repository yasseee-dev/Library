package net.yasseee.library.storage.adapters.time;

import com.squareup.moshi.FromJson;
import com.squareup.moshi.ToJson;
import net.yasseee.library.storage.adapters.Adapter;

import java.time.LocalDate;

public class LocalDateAdapter implements Adapter<LocalDate> {

    @Override @ToJson
    public String toJson(LocalDate value) {
        return value != null ? value.toString() : null;
    }

    @Override @FromJson
    public LocalDate fromJson(String value) {
        return value != null ? LocalDate.parse(value) : null;
    }
}
