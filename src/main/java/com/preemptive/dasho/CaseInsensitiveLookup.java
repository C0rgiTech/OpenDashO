package com.preemptive.dasho;

import com.preemptive.dasho.StringFunction;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class CaseInsensitiveLookup<I>
implements StringFunction<I> {
    private final Map<String, I> values;

    public CaseInsensitiveLookup(Map<String, I> param1) {
        this.values = new ConcurrentHashMap<String, I>(param1);
    }

    @Override
    public I lookup(String param1) {
        if (param1 == null) {
            return null;
        }
        return this.values.get(param1.toLowerCase(Locale.ROOT));
    }

    public String toString() {
        return this.values.toString();
    }
}

