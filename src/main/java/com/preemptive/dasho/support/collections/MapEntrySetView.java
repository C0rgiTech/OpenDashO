package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.android.dex.ImmutableHashSet;
import com.preemptive.dasho.android.dex.ImmutableMap;
import java.io.Serializable;
import java.util.Map;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public abstract class MapEntrySetView<K, V>
extends ImmutableHashSet<Map.Entry<K, V>> {
    public abstract ImmutableMap<K, V> entrySet();

    @Override
    public int size() {
        return this.entrySet().size();
    }

    @Override
    public boolean contains(@NullableDecl Object param1) {
        if (param1 instanceof Map.Entry) {
            Map.Entry v2 = (Map.Entry)param1;
            V v3 = this.entrySet().get(v2.getKey());
            return v3 != null && v3.equals(v2.getValue());
        }
        return false;
    }

    @Override
    public final boolean isEmpty() {
        return this.entrySet().isEmpty2();
    }

    @Override
    public final boolean isHashCodeFast() {
        return this.entrySet().isPartialView();
    }

    @Override
    public int hashCode() {
        return this.entrySet().hashCode();
    }

    @Override
    public final Object writeReplace() {
        return new EntrySetSerializedForm<K, V>(this.entrySet());
    }

    private static class EntrySetSerializedForm<K, V>
    implements Serializable {
        public final ImmutableMap<K, V> map;
        private static final long serialVersionUID = 0L;

        public EntrySetSerializedForm(ImmutableMap<K, V> param1) {
            this.map = param1;
        }

        public final Object readResolve() {
            return this.map.entrySet();
        }
    }
}
