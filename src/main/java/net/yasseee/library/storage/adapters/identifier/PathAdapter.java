package net.yasseee.library.storage.adapters.identifier;

import com.squareup.moshi.FromJson;
import com.squareup.moshi.ToJson;
import net.yasseee.library.storage.adapters.Adapter;

import java.nio.file.Path;
import java.nio.file.Paths;

public class PathAdapter implements Adapter<Path> {

    @Override @ToJson
    public String toJson(Path value) {
        return value != null ? value.toString() : null;
    }

    @Override @FromJson
    public Path fromJson(String value) {
        return value != null ? Paths.get(value) : null;
    }
}
