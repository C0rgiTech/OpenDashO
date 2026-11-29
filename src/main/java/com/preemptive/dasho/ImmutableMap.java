package com.preemptive.dasho;

import com.google.errorprone.annotations.concurrent.LazyInit;
import com.preemptive.dasho.CollectionFactory;
import com.preemptive.dasho.ImmutableCollection;
import com.preemptive.dasho.ImmutableHashSet;
import com.preemptive.dasho.ImmutableMapImpl;
import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.Preconditions5;
import com.preemptive.dasho.SetUtils;
import java.io.Serializable;
import java.util.AbstractMap;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import org.checkerframework.checker.nullness.compatqual.MonotonicNonNullDecl;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public abstract class ImmutableMap<K, V>
implements Map<K, V>,
Serializable {
    public static final Map.Entry<?, ?>[] EMPTY_ENTRY_ARRAY = new Map.Entry[0];
    @LazyInit
    private transient ImmutableHashSet<Map.Entry<K, V>> entrySet;
    @LazyInit
    private transient ImmutableHashSet<K> keySet;
    @LazyInit
    private transient ImmutableCollection<V> values;

    public static <K, V> ImmutableMap<K, V> creatett() {
        return (ImmutableMap<K, V>)(ImmutableMap<?, ?>)ImmutableMapImpl.EMPTY_INSTANCE;
    }

    @Override
    @Deprecated
    public final V put(K param1, V param2) {
        throw new UnsupportedOperationException();
    }

    @Override
    @Deprecated
    public final V remove(Object param1) {
        throw new UnsupportedOperationException();
    }

    @Override
    @Deprecated
    public final void putAll(Map<? extends K, ? extends V> param1) {
        throw new UnsupportedOperationException();
    }

    @Override
    @Deprecated
    public final void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isEmpty() {
        return this.size() == 0;
    }

    @Override
    public boolean containsKey(@NullableDecl Object param1) {
        if (this.get(param1) == null) return false;
        return true;
    }

    @Override
    public boolean containsValue(@NullableDecl Object param1) {
        return ((ImmutableCollection)this.values()).contains(param1);
    }

    @Override
    public abstract V get(@NullableDecl Object var1);

    @Override
    public final V getOrDefault(@NullableDecl Object param1, @NullableDecl V param2) {
        V v;
        V v3 = this.get(param1);
        if (v3 != null) {
            v = v3;
            return v;
        }
        v = param2;
        return v;
    }

    @Override
    public ImmutableHashSet<Map.Entry<K, V>> entrySet() {
        ImmutableHashSet<Map.Entry<K, V>> immutableHashSet;
        ImmutableHashSet<Map.Entry<K, V>> v1 = this.entrySet;
        if (v1 == null) {
            immutableHashSet = this.entrySet = this.entrySet2();
            return immutableHashSet;
        }
        immutableHashSet = v1;
        return immutableHashSet;
    }

    public abstract ImmutableHashSet<Map.Entry<K, V>> entrySet2();

    @Override
    public ImmutableHashSet<K> keySet() {
        ImmutableHashSet<K> immutableHashSet;
        ImmutableHashSet<K> v1 = this.keySet;
        if (v1 == null) {
            immutableHashSet = this.keySet = this.keySet2();
            return immutableHashSet;
        }
        immutableHashSet = v1;
        return immutableHashSet;
    }

    public abstract ImmutableHashSet<K> keySet2();

    @Override
    public ImmutableCollection<V> values() {
        ImmutableCollection<V> immutableCollection;
        ImmutableCollection<V> v1 = this.values;
        if (v1 == null) {
            immutableCollection = this.values = this.values2();
            return immutableCollection;
        }
        immutableCollection = v1;
        return immutableCollection;
    }

    public abstract ImmutableCollection<V> values2();

    @Override
    public boolean equals(@NullableDecl Object param1) {
        return CollectionFactory.containsValue(this, param1);
    }

    public abstract boolean isEmpty2();

    @Override
    public int hashCode() {
        return SetUtils.hashCode(this.entrySet());
    }

    public final boolean isPartialView() {
        return false;
    }

    public String toString() {
        return CollectionFactory.joinKeys(this);
    }

    public Object writeReplace() {
        return new SerializedForm(this);
    }

    public static class SerializedForm
    implements Serializable {
        private final Object[] keys;
        private final Object[] values;
        private static final long serialVersionUID = 0L;

        public SerializedForm(ImmutableMap<?, ?> param1) {
            this.keys = new Object[param1.size()];
            this.values = new Object[param1.size()];
            int v2 = 0;
            Iterator v3 = ((ImmutableHashSet)param1.entrySet()).iterator();
            while (v3.hasNext()) {
                Map.Entry v4 = (Map.Entry)v3.next();
                this.keys[v2] = v4.getKey();
                this.values[v2] = v4.getValue();
                ++v2;
            }
            return;
        }

        public Object readResolve() {
            Builder<Object, Object> v1 = new Builder<Object, Object>(this.keys.length);
            return this.readResolve(v1);
        }

        public final Object readResolve(Builder<Object, Object> param1) {
            for (int v2 = 0; v2 < this.keys.length; ++v2) {
                param1.put(this.keys[v2], this.values[v2]);
            }
            return param1.build();
        }
    }

    public static class Builder<K, V> {
        @MonotonicNonNullDecl
        public Comparator<? super V> comparator;
        public Object[] entries;
        public int size;
        public boolean entriesUsed;

        public Builder() {
            this(4);
        }

        public Builder(int param1) {
            this.entries = new Object[2 * param1];
            this.size = 0;
            this.entriesUsed = false;
        }

        private void ensureCapacity(int param1) {
            if (param1 << 1 > this.entries.length) {
                this.entries = Arrays.copyOf(this.entries, ImmutableCollection.Builder.expandedCapacity(this.entries.length, param1 << 1));
                this.entriesUsed = false;
            }
        }

        public Builder<K, V> put(K param1, V param2) {
            this.ensureCapacity(this.size + 1);
            Preconditions5.checkEntryNotNull(param1, param2);
            this.entries[2 * this.size] = param1;
            this.entries[2 * this.size + 1] = param2;
            ++this.size;
            return this;
        }

        public ImmutableMap<K, V> build() {
            this.sortEntries();
            this.entriesUsed = true;
            return ImmutableMapImpl.buildWithKeyTable(this.size, this.entries);
        }

        public final void sortEntries() {
            if (this.comparator == null) return;
            if (this.entriesUsed) {
                this.entries = Arrays.copyOf(this.entries, 2 * this.size);
            }
            Map.Entry[] v1 = new Map.Entry[this.size];
            int v2 = 0;
            while (true) {
                if (v2 >= this.size) {
                    Arrays.sort(v1, 0, this.size, (java.util.Comparator<Map.Entry>)(java.util.Comparator<?>)Ordering.from(this.comparator).onResultOf(CollectionFactory.newReverseComparator()));
                    v2 = 0;
                    while (true) {
                        if (v2 >= this.size) {
                            return;
                        }
                        this.entries[2 * v2] = v1[v2].getKey();
                        this.entries[2 * v2 + 1] = v1[v2].getValue();
                        ++v2;
                    }
                }
                v1[v2] = new AbstractMap.SimpleImmutableEntry<Object, Object>(this.entries[2 * v2], this.entries[2 * v2 + 1]);
                ++v2;
            }
        }
    }
}

