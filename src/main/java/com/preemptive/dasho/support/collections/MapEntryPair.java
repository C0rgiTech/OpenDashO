package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.reflect.ObjectEquality;
import java.util.Map;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public abstract class MapEntryPair<K, V>
implements Map.Entry<K, V> {
    @Override
    public abstract K getKey();

    @Override
    public abstract V getValue();

    @Override
    public V setValue(V param1) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean equals(@NullableDecl Object param1) {
        if (!(param1 instanceof Map.Entry)) return false;
        Map.Entry v2 = (Map.Entry)param1;
        if (!ObjectEquality.equal(this.getKey(), v2.getKey())) return false;
        if (!ObjectEquality.equal(this.getValue(), v2.getValue())) return false;
        return true;
    }

    @Override
    public int hashCode() {
        int n;
        K v1 = this.getKey();
        V v2 = this.getValue();
        int n2 = v1 == null ? 0 : v1.hashCode();
        if (v2 == null) {
            n = 0;
            return n2 ^ n;
        }
        n = v2.hashCode();
        return n2 ^ n;
    }

    public String toString() {
        return this.getKey() + "=" + this.getValue();
    }
}
