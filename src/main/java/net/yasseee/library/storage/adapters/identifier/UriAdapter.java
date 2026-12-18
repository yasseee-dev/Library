package net.yasseee.library.storage.adapters.identifier;

import com.squareup.moshi.FromJson;
import com.squareup.moshi.ToJson;
import net.yasseee.library.storage.adapters.Adapter;

import java.net.URI;

public class UriAdapter implements Adapter<URI> {

    @Override @ToJson
    public String toJson(URI value) {
        return value != null ? value.toString() : null;
    }

    @Override @FromJson
    public URI fromJson(String value) {
        return value != null ? URI.create(value) : null;
    }
}
