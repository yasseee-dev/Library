package net.yasseee.library.storage.adapters.number;

import com.squareup.moshi.FromJson;
import com.squareup.moshi.ToJson;
import net.yasseee.library.storage.adapters.Adapter;

import java.math.BigInteger;

public class BigIntegerAdapter implements Adapter<BigInteger> {

    @Override @ToJson
    public String toJson(BigInteger value) {
        return value != null ? value.toString() : null;
    }

    @Override @FromJson
    public BigInteger fromJson(String value) {
        return value != null ? new BigInteger(value) : null;
    }
}
