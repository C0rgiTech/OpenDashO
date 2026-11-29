package com.preemptive.dasho;

import com.preemptive.dasho.ImmutableBiMap;
import com.preemptive.dasho.ImmutableHashSet;
import com.preemptive.dasho.ImmutableMapImpl;
import java.util.Map;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class ImmutableBiMap2<K, V>
extends ImmutableBiMap<K, V> {
    public static final ImmutableBiMap2<Object, Object> EMPTY = new ImmutableBiMap2();
    private final transient int[] hashTable;
    public final transient Object[] alternatingKeysAndValues;
    private final transient int size;
    private final transient int mask;
    private final transient ImmutableBiMap2<V, K> inverse;

    private ImmutableBiMap2() {
        this.hashTable = null;
        this.alternatingKeysAndValues = new Object[0];
        this.size = 0;
        this.mask = 0;
        this.inverse = (ImmutableBiMap2<V, K>)(ImmutableBiMap2)this;
    }

    public ImmutableBiMap2(Object[] param1, int param2) {
        this.alternatingKeysAndValues = param1;
        this.mask = param2;
        this.size = 0;
        int v3 = param2 >= 2 ? ImmutableHashSet.spreadHashCode(param2) : 0;
        this.hashTable = ImmutableMapImpl.buildKeyTable(param1, param2, v3, 0);
        int[] v4 = ImmutableMapImpl.buildKeyTable(param1, param2, v3, 1);
        this.inverse = (ImmutableBiMap2<V, K>)(ImmutableBiMap2)new ImmutableBiMap2(v4, param1, param2, this);
    }

    private ImmutableBiMap2(int[] param1, Object[] param2, int param3, ImmutableBiMap2<V, K> param4) {
        this.hashTable = param1;
        this.alternatingKeysAndValues = param2;
        this.size = 1;
        this.mask = param3;
        this.inverse = param4;
    }

    @Override
    public int size() {
        return this.mask;
    }

    @Override
    public ImmutableBiMap<V, K> inverse() {
        return this.inverse;
    }

    @Override
    public V get(@NullableDecl Object param1) {
        return (V)ImmutableMapImpl.lookupEntry(this.hashTable, this.alternatingKeysAndValues, this.mask, this.size, param1);
    }

    @Override
    public final ImmutableHashSet<Map.Entry<K, V>> entrySet2() {
        return new ImmutableMapImpl.EntrySet(this, this.alternatingKeysAndValues, this.size, this.mask);
    }

    @Override
    public ImmutableHashSet<V> values2() {
        return this.inverse().keySet();
    }

    public final ImmutableHashSet<K> keySet2() {
        ImmutableMapImpl.EntryIterator v1 = new ImmutableMapImpl.EntryIterator(this.alternatingKeysAndValues, this.size, this.mask);
        return new ImmutableMapImpl.KeySet<K>(this, (ImmutableList<K>)(ImmutableList)v1);
    }

    @Override
    public final boolean isEmpty2() {
        return false;
    }
}

