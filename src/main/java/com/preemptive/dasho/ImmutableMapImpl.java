package com.preemptive.dasho;

import com.preemptive.dasho.HashMixers;
import com.preemptive.dasho.ImmutableCollection;
import com.preemptive.dasho.ImmutableHashSet;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.ImmutableMap;
import com.preemptive.dasho.Preconditions;
import com.preemptive.dasho.Preconditions5;
import com.preemptive.dasho.UnmodifiableIterator;
import java.util.AbstractMap;
import java.util.Arrays;
import java.util.Map;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class ImmutableMapImpl<K, V>
extends ImmutableMap<K, V> {
    public static final ImmutableMap<Object, Object> EMPTY_INSTANCE = new ImmutableMapImpl<Object, Object>(null, new Object[0], 0);
    private final transient int[] keyTable;
    public final transient Object[] entries;
    private final transient int size;
    private static final long serialVersionUID = 0L;

    public static <K, V> ImmutableMapImpl<K, V> buildWithKeyTable(int param0, Object[] param1) {
        if (param0 == 0) {
            return (ImmutableMapImpl)EMPTY_INSTANCE;
        }
        if (param0 != 1) {
            Preconditions.checkPositionIndex(param0, param1.length >> 1);
            int v2 = ImmutableHashSet.spreadHashCode(param0);
            int[] v3 = ImmutableMapImpl.buildKeyTable(param1, param0, v2, 0);
            return new ImmutableMapImpl<K, V>(v3, param1, param0);
        }
        Preconditions5.checkEntryNotNull(param1[0], param1[1]);
        return new ImmutableMapImpl<K, V>(null, param1, 1);
    }

    public static int[] buildKeyTable(Object[] param0, int param1, int param2, int param3) {
        if (param1 == 1) {
            Preconditions5.checkEntryNotNull(param0[param3], param0[param3 ^ 1]);
            return null;
        }
        int v4 = param2 - 1;
        int[] v5 = new int[param2];
        Arrays.fill(v5, -1);
        int v6 = 0;
        boolean bl = true;
        while (true) {
            int v9 = 0;
            Object v8 = null;
            Object v7 = null;
            int v10;
            block8: {
                block7: {
                    if (bl && !(bl = false) && true) break block7;
                    v10 = v5[v9 &= v4];
                    if (v10 != -1) break block8;
                    v5[v9] = 2 * v6 + param3;
                    ++v6;
                }
                if (v6 >= param1) {
                    return v5;
                }
                v7 = param0[2 * v6 + param3];
                v8 = param0[2 * v6 + (param3 ^ 1)];
                Preconditions5.checkEntryNotNull(v7, v8);
                v9 = HashMixers.mix32(v7.hashCode());
                continue;
            }
            if (param0[v10].equals(v7)) {
                throw new IllegalArgumentException("Multiple entries with same key: " + v7 + "=" + v8 + " and " + param0[v10] + "=" + param0[v10 ^ 1]);
            }
            ++v9;
        }
    }

    private ImmutableMapImpl(int[] param1, Object[] param2, int param3) {
        this.keyTable = param1;
        this.entries = param2;
        this.size = param3;
    }

    @Override
    public int size() {
        return this.size;
    }

    @Override
    @NullableDecl
    public V get(@NullableDecl Object param1) {
        return (V)ImmutableMapImpl.lookupEntry(this.keyTable, this.entries, this.size, 0, param1);
    }

    public static Object lookupEntry(@NullableDecl int[] param0, @NullableDecl Object[] param1, int param2, int param3, @NullableDecl Object param4) {
        if (param4 == null) {
            return null;
        }
        if (param2 == 1) {
            if (!param1[param3].equals(param4)) {
                return null;
            }
            var object = param1[param3 ^ 1];
            return object;
        }
        if (param0 == null) {
            return null;
        }
        int v5 = param0.length - 1;
        int v6 = HashMixers.mix32(param4.hashCode());
        int v7 = 0;
        while ((v7 = param0[v6 &= v5]) != -1) {
            if (param1[v7].equals(param4)) {
                return param1[v7 ^ 1];
            }
            ++v6;
        }
        return null;
    }

    @Override
    public final ImmutableHashSet<Map.Entry<K, V>> entrySet2() {
        return new EntrySet(this, this.entries, 0, this.size);
    }

    @Override
    public final ImmutableHashSet<K> keySet2() {
        EntryIterator v1 = new EntryIterator(this.entries, 0, this.size);
        return new KeySet<K>(this, (ImmutableList<K>)(ImmutableList<?>)v1);
    }

    @Override
    public final ImmutableCollection<V> values2() {
        return (ImmutableCollection<V>)(ImmutableCollection<?>)new EntryIterator(this.entries, 1, this.size);
    }

    @Override
    public final boolean isEmpty2() {
        return false;
    }

    public static final class KeySet<K>
    extends ImmutableHashSet<K> {
        private final transient ImmutableMap<K, ?> map;
        private final transient ImmutableList<K> keys;

        public KeySet(ImmutableMap<K, ?> param1, ImmutableList<K> param2) {
            this.map = param1;
            this.keys = param2;
        }

        @Override
        public UnmodifiableIterator<K> iterator() {
            return this.asList().iterator();
        }

        @Override
        public final int copyInto(Object[] param1, int param2) {
            return this.asList().copyInto(param1, param2);
        }

        @Override
        public ImmutableList<K> asList() {
            return this.keys;
        }

        @Override
        public boolean contains(@NullableDecl Object param1) {
            if (this.map.get(param1) == null) return false;
            return true;
        }

        @Override
        public final boolean isEmpty() {
            return true;
        }

        @Override
        public int size() {
            return this.map.size();
        }
    }

    public static final class EntryIterator
    extends ImmutableList<Object> {
        private final transient Object[] entries;
        private final transient int offset;
        private final transient int entryCount;

        public EntryIterator(Object[] param1, int param2, int param3) {
            this.entries = param1;
            this.offset = param2;
            this.entryCount = param3;
        }

        public Object get(int param1) {
            Preconditions.checkElementIndex(param1, this.entryCount);
            return this.entries[2 * param1 + this.offset];
        }

        @Override
        public final boolean isEmpty() {
            return true;
        }

        @Override
        public int size() {
            return this.entryCount;
        }
    }

    public static class EntrySet<K, V>
    extends ImmutableHashSet<Map.Entry<K, V>> {
        private final transient ImmutableMap<K, V> map;
        private final transient Object[] entries;
        private final transient int offset;
        private final transient int entryCount;

        public EntrySet(ImmutableMap<K, V> param1, Object[] param2, int param3, int param4) {
            this.map = param1;
            this.entries = param2;
            this.offset = param3;
            this.entryCount = param4;
        }

        @Override
        public UnmodifiableIterator<Map.Entry<K, V>> iterator() {
            return (UnmodifiableIterator<Map.Entry<K, V>>)(UnmodifiableIterator<?>)(new EntryIterator(this.entries, this.offset, this.entryCount)).iterator();
        }

        @Override
        public final int copyInto(Object[] param1, int param2) {
            return (new EntryIterator(this.entries, this.offset, this.entryCount)).copyInto(param1, param2);
        }

        @Override
        public boolean contains(Object param1) {
            if (!(param1 instanceof Map.Entry)) return false;
            Map.Entry v2 = (Map.Entry)param1;
            var v3 = v2.getKey();
            var v4 = v2.getValue();
            if (v4 == null) return false;
            if (!v4.equals(this.map.get(v3))) return false;
            return true;
        }

        @Override
        public final boolean isEmpty() {
            return true;
        }

        @Override
        public int size() {
            return this.entryCount;
        }
    }
}

