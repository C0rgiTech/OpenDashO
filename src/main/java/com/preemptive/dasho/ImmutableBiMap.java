package com.preemptive.dasho;

import com.preemptive.dasho.ImmutableBiMap2;
import com.preemptive.dasho.ImmutableHashSet;
import com.preemptive.dasho.ImmutableMap;
import com.preemptive.dasho.NullableMap;

public abstract class ImmutableBiMap<K, V>
extends ImmutableMap<K, V>
implements NullableMap<K, V> {
    public static <K, V> ImmutableBiMap<K, V> createu2() {
        return (ImmutableBiMap<K, V>)(ImmutableBiMap)ImmutableBiMap2.EMPTY;
    }

    public abstract ImmutableBiMap<V, K> inverse();

    @Override
    public ImmutableHashSet<V> values() {
        return this.inverse().keySet();
    }

    public final ImmutableHashSet<V> unsupportedValues() {
        throw new AssertionError((Object)"should never be called");
    }

    @Override
    public final Object writeReplace() {
        return new SerializationProxy(this);
    }

    private static class SerializationProxy
    extends ImmutableMap.SerializedForm {
        private static final long serialVersionUID = 0L;

        public SerializationProxy(ImmutableBiMap<?, ?> param1) {
            super(param1);
        }

        @Override
        public final Object readResolve() {
            Builder v1 = new Builder();
            return this.readResolve((ImmutableMap.Builder)v1);
        }
    }

    public static final class Builder<K, V>
    extends ImmutableMap.Builder<K, V> {
        public Builder<K, V> put(K param1, V param2) {
            super.put(param1, param2);
            return this;
        }

        @Override
        public ImmutableBiMap<K, V> build() {
            if (this.size == 0) {
                return ImmutableBiMap.createu2();
            }
            this.sortEntries();
            this.entriesUsed = true;
            return new ImmutableBiMap2(this.entries, this.size);
        }
    }
}

