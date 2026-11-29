package com.preemptive.dasho;

import com.preemptive.dasho.HeaderMap;

public abstract class CachedAttribute<V>
implements HeaderMap<V> {
    public final boolean enabled;

    public CachedAttribute(boolean param1) {
        this.enabled = param1;
    }

    @Override
    public boolean contains(V param1) {
        return this.put(param1.toString(), param1);
    }

    @Override
    public V getField(String param1) {
        V v2 = this.getFirst(param1);
        this.put(param1, null);
        return v2;
    }

    @Override
    public V getFirst(String param1) {
        return (V)this.getSubstring(param1, 0, param1.length());
    }

    public boolean isEnabled() {
        return this.enabled;
    }
}

