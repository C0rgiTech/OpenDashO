package com.preemptive.dasho.support.http;


public class NamedOptionResolver
implements CookieSpecProvider {
    private final String[] optionNames;
    private volatile CookieSpec2 optionMap;

    public NamedOptionResolver(String[] param1) {
        this.optionNames = param1;
    }

    public NamedOptionResolver() {
        this(null);
    }

    @Override
    public CookieSpec2 createCookieSpec(HttpContext param1) {
        if (this.optionMap != null) return this.optionMap;
        NamedOptionResolver v2 = this;
        synchronized (v2) {
            if (this.optionMap != null) return this.optionMap;
            this.optionMap = new NetscapeDraftSpec(this.optionNames);
            return this.optionMap;
        }
    }
}
