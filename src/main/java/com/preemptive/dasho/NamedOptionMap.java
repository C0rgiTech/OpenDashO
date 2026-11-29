package com.preemptive.dasho;

import com.preemptive.dasho.CookieAttributeHandler;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.CookieSpec2;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class NamedOptionMap
implements CookieSpec2 {
    private final Map<String, CookieAttributeHandler> optionsByName;

    public NamedOptionMap() {
        this.optionsByName = new ConcurrentHashMap<String, CookieAttributeHandler>(10);
    }

    public NamedOptionMap(CookieAttributeHandler3 ... param1) {
        this.optionsByName = new ConcurrentHashMap<String, CookieAttributeHandler>(param1.length);
        int v2 = param1.length;
        int v3 = 0;
        while (v3 < v2) {
            CookieAttributeHandler3 v4 = param1[v3];
            this.optionsByName.put(v4.getAttributeName(), v4);
            ++v3;
        }
    }

    public CookieAttributeHandler getOption(String param1) {
        return this.optionsByName.get(param1);
    }

    public Collection<CookieAttributeHandler> getOptions() {
        return this.optionsByName.values();
    }
}

