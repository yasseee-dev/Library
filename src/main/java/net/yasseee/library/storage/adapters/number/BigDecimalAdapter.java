package net.yasseee.library.storage.adapters.number;

import com.squareup.moshi.FromJson;
import com.squareup.moshi.ToJson;
import net.yasseee.library.storage.adapters.Adapter;

import java.math.BigDecimal;

public class BigDecimalAdapter implements Adapter<BigDecimal> {

    @Override @ToJson
    public String toJson(BigDecimal value) {
        return value != null ? value.toPlainString() : null;
    }

    @Override @FromJson
    public BigDecimal fromJson(String value) {
        return value != null ? new BigDecimal(value) : null;
    }

}
