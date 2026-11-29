package com.preemptive.dasho;

import com.preemptive.dasho.HashMixers;
import com.preemptive.dasho.ImmutableCollection;
import com.preemptive.dasho.MapEntryPair;
import com.preemptive.dasho.NullableMap;
import com.preemptive.dasho.ObjectEquality;
import com.preemptive.dasho.Preconditions;
import com.preemptive.dasho.Preconditions5;
import com.preemptive.dasho.SerializationUtils;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class CompactHashMap<K, V>
extends AbstractMap<K, V>
implements NullableMap<K, V>,
Serializable {
    public transient K[] keys;
    public transient V[] values;
    public transient int entries;
    public transient int size;
    private transient int[] table;
    private transient int[] entriesTable;
    private transient int[] nextTable;
    private transient int[] hashTable;
    @NullableDecl
    private transient int threshold;
    @NullableDecl
    private transient int loadFactor;
    private transient int[] insertionOrder;
    private transient int[] removalOrder;
    private transient Set<K> keySet;
    private transient Set<V> valuesView;
    private transient Set<Map.Entry<K, V>> entrySet;

    public static <K, V> CompactHashMap<K, V> create() {
        return CompactHashMap.createWithExpectedSize(16);
    }

    public static <K, V> CompactHashMap<K, V> createWithExpectedSize(int param0) {
        return new CompactHashMap<K, V>(param0);
    }

    private CompactHashMap(int param1) {
        this.init(param1);
    }

    public final void init(int param1) {
        Preconditions5.checkNonnegative(param1, "expectedSize");
        int v2 = HashMixers.capacity(param1, 1.0);
        this.entries = 0;
        this.keys = (K[])new Object[param1];
        this.values = (V[])new Object[param1];
        this.table = CompactHashMap.newTable(v2);
        this.entriesTable = CompactHashMap.newTable(v2);
        this.nextTable = CompactHashMap.newTable(param1);
        this.hashTable = CompactHashMap.newTable(param1);
        this.threshold = -2;
        this.loadFactor = -2;
        this.insertionOrder = CompactHashMap.newTable(param1);
        this.removalOrder = CompactHashMap.newTable(param1);
    }

    private static int[] newTable(int param0) {
        int[] v1 = new int[param0];
        Arrays.fill(v1, -1);
        return v1;
    }

    private static int[] resizeTable(int[] param0, int param1) {
        int v2 = param0.length;
        int[] v3 = Arrays.copyOf(param0, param1);
        Arrays.fill(v3, v2, param1, -1);
        return v3;
    }

    @Override
    public int size() {
        return this.entries;
    }

    private final void resizeMe(int param1) {
        int v3;
        int v2;
        if (this.nextTable.length < param1) {
            v2 = this.nextTable.length;
            v3 = ImmutableCollection.Builder.expandedCapacity(v2, param1);
            this.keys = Arrays.copyOf(this.keys, v3);
            this.values = Arrays.copyOf(this.values, v3);
            this.nextTable = CompactHashMap.resizeTable(this.nextTable, v3);
            this.hashTable = CompactHashMap.resizeTable(this.hashTable, v3);
            this.insertionOrder = CompactHashMap.resizeTable(this.insertionOrder, v3);
            this.removalOrder = CompactHashMap.resizeTable(this.removalOrder, v3);
        }
        if (this.table.length < param1) {
            v2 = HashMixers.capacity(param1, 1.0);
            this.table = CompactHashMap.newTable(v2);
            this.entriesTable = CompactHashMap.newTable(v2);
            v3 = 0;
            while (v3 < this.entries) {
                int v4 = HashMixers.hash(this.keys[v3]);
                int v5 = this.hashTableSize(v4);
                this.nextTable[v3] = this.table[v5];
                this.table[v5] = v3;
                int v6 = HashMixers.hash(this.values[v3]);
                int v7 = this.hashTableSize(v6);
                this.hashTable[v3] = this.entriesTable[v7];
                this.entriesTable[v7] = v3++;
            }
        }
    }

    private final int hashTableSize(int param1) {
        return param1 & this.table.length - 1;
    }

    public final int hash(@NullableDecl Object param1) {
        return this.indexOfWithHash(param1, HashMixers.hash(param1));
    }

    public final int indexOfWithHash(@NullableDecl Object param1, int param2) {
        return this.findEntry(param1, param2, this.table, this.nextTable, this.keys);
    }

    public final int indexOf(@NullableDecl Object param1) {
        return this.removeEntryByObject(param1, HashMixers.hash(param1));
    }

    public final int removeEntryByObject(@NullableDecl Object param1, int param2) {
        return this.findEntry(param1, param2, this.entriesTable, this.hashTable, this.values);
    }

    public final int findEntry(@NullableDecl Object param1, int param2, int[] param3, int[] param4, Object[] param5) {
        int v6 = param3[this.hashTableSize(param2)];
        while (v6 != -1) {
            if (ObjectEquality.equal(param5[v6], param1)) {
                return v6;
            }
            v6 = param4[v6];
        }
        return -1;
    }

    @Override
    public boolean containsKey(@NullableDecl Object param1) {
        if (this.hash(param1) == -1) return false;
        return true;
    }

    @Override
    public boolean containsValue(@NullableDecl Object param1) {
        return this.indexOf(param1) != -1;
    }

    @Override
    @NullableDecl
    public V get(@NullableDecl Object param1) {
        V v;
        int v2 = this.hash(param1);
        if (v2 == -1) {
            v = null;
            return v;
        }
        v = this.values[v2];
        return v;
    }

    @Override
    public V put(@NullableDecl K param1, @NullableDecl V param2) {
        return this.putEntry(param1, param2, false);
    }

    @NullableDecl
    public final V putEntry(@NullableDecl K param1, @NullableDecl V param2, boolean param3) {
        int v4 = HashMixers.hash(param1);
        int v5 = this.indexOfWithHash(param1, v4);
        if (v5 != -1) {
            V v6 = this.values[v5];
            if (ObjectEquality.equal(v6, param2)) {
                return param2;
            }
            this.insertEntry(v5, param2, param3);
            return v6;
        }
        int v6 = HashMixers.hash(param2);
        int v7 = this.removeEntryByObject(param2, v6);
        if (param3) {
            if (v7 != -1) {
                this.writeOrder(v7, v6);
            }
        } else {
            Preconditions.checkArgumentWithTemplate(v7 == -1, "Value already present: %s", param2);
        }
        this.resizeMe(this.entries + 1);
        this.keys[this.entries] = param1;
        this.values[this.entries] = param2;
        this.removeEntry(this.entries, v4);
        CompactHashMap compactHashMap = this;
        compactHashMap.swapEntries(compactHashMap.entries, v6);
        this.moveLastEntry(this.loadFactor, this.entries);
        this.moveLastEntry(this.entries, -2);
        ++this.entries;
        ++this.size;
        return null;
    }

    private final void moveLastEntry(int param1, int param2) {
        if (param1 == -2) {
            this.threshold = param2;
        } else {
            this.removalOrder[param1] = param2;
        }
        if (param2 == -2) {
            this.loadFactor = param1;
            return;
        }
        this.insertionOrder[param2] = param1;
    }

    private final void removeEntry(int param1, int param2) {
        Preconditions.checkArgument(param1 != -1);
        int v3 = this.hashTableSize(param2);
        this.nextTable[param1] = this.table[v3];
        this.table[v3] = param1;
    }

    private final void swapEntries(int param1, int param2) {
        Preconditions.checkArgument(param1 != -1);
        int v3 = this.hashTableSize(param2);
        this.hashTable[param1] = this.entriesTable[v3];
        this.entriesTable[v3] = param1;
    }

    private final void adjustAfterRemove(int param1, int param2) {
        Preconditions.checkArgument(param1 != -1);
        int v3 = this.hashTableSize(param2);
        if (this.table[v3] == param1) {
            this.table[v3] = this.nextTable[param1];
            this.nextTable[param1] = -1;
            return;
        }
        int v4 = this.table[v3];
        int v5 = this.nextTable[v4];
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                v4 = v5;
                v5 = this.nextTable[v5];
            }
            if (v5 == -1) {
                throw new AssertionError((Object)("Expected to find entry with key " + this.keys[param1]));
            }
        } while (v5 != param1);
        this.nextTable[v4] = this.nextTable[param1];
        this.nextTable[param1] = -1;
    }

    private final void linkEntries(int param1, int param2) {
        Preconditions.checkArgument(param1 != -1);
        int v3 = this.hashTableSize(param2);
        if (this.entriesTable[v3] == param1) {
            this.entriesTable[v3] = this.hashTable[param1];
            this.hashTable[param1] = -1;
            return;
        }
        int v4 = this.entriesTable[v3];
        int v5 = this.hashTable[v4];
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                v4 = v5;
                v5 = this.hashTable[v5];
            }
            if (v5 == -1) {
                throw new AssertionError((Object)("Expected to find entry with value " + this.values[param1]));
            }
        } while (v5 != param1);
        this.hashTable[v4] = this.hashTable[param1];
        this.hashTable[param1] = -1;
    }

    private final void insertEntry(int param1, @NullableDecl V param2, boolean param3) {
        Preconditions.checkArgument(param1 != -1);
        int v4 = HashMixers.hash(param2);
        int v5 = this.removeEntryByObject(param2, v4);
        if (v5 != -1) {
            if (!param3) {
                throw new IllegalArgumentException("Value already present in map: " + param2);
            }
            this.writeOrder(v5, v4);
            if (param1 == this.entries) {
                param1 = v5;
            }
        }
        this.linkEntries(param1, HashMixers.hash(this.values[param1]));
        this.values[param1] = param2;
        this.swapEntries(param1, v4);
    }

    @Override
    @NullableDecl
    public V remove(@NullableDecl Object param1) {
        int v2 = HashMixers.hash(param1);
        int v3 = this.indexOfWithHash(param1, v2);
        if (v3 == -1) {
            return null;
        }
        V v4 = this.values[v3];
        this.unlinkEntry(v3, v2);
        return v4;
    }

    public final void clearEntry(int param1) {
        this.unlinkEntry(param1, HashMixers.hash(this.keys[param1]));
    }

    private final void rehashEntry(int param1, int param2, int param3) {
        Preconditions.checkArgument(param1 != -1);
        this.adjustAfterRemove(param1, param2);
        this.linkEntries(param1, param3);
        int v4 = this.insertionOrder[param1];
        int v5 = this.removalOrder[param1];
        this.moveLastEntry(v4, v5);
        this.truncateOrder(this.entries - 1, param1);
        this.keys[this.entries - 1] = null;
        this.values[this.entries - 1] = null;
        --this.entries;
        ++this.size;
    }

    public final void unlinkEntry(int param1, int param2) {
        this.rehashEntry(param1, param2, HashMixers.hash(this.values[param1]));
    }

    public final void writeOrder(int param1, int param2) {
        this.rehashEntry(param1, HashMixers.hash(this.keys[param1]), param2);
    }

   private final void truncateOrder(int param1, int param2) {
      if (param1 != param2) {
         int v3 = this.insertionOrder[param1];
         int v4 = this.removalOrder[param1];
         this.moveLastEntry(v3, param2);
         this.moveLastEntry(param2, v4);
         var v5 = this.keys[param1];
         var v6 = this.values[param1];
         this.keys[param2] = (K)v5;
         this.values[param2] = (V)v6;
         int v7 = HashMixers.hash(v5);
         int v8 = this.hashTableSize(v7);
         if (this.table[v8] == param1) {
            this.table[v8] = param2;
         } else {
            int v9 = this.table[v8];

            for (int v10 = this.nextTable[v9]; v10 != param1; v10 = this.nextTable[v10]) {
               v9 = v10;
            }

            this.nextTable[v9] = param2;
         }

         this.nextTable[param2] = this.nextTable[param1];
         this.nextTable[param1] = -1;
         int var13 = HashMixers.hash(v6);
         int var14 = this.hashTableSize(var13);
         if (this.entriesTable[var14] == param1) {
            this.entriesTable[var14] = param2;
         } else {
            int v11 = this.entriesTable[var14];

            for (int v12 = this.hashTable[v11]; v12 != param1; v12 = this.hashTable[v12]) {
               v11 = v12;
            }

            this.hashTable[v11] = param2;
         }

         this.hashTable[param2] = this.hashTable[param1];
         this.hashTable[param1] = -1;
      }
   }

    @Override
    public void clear() {
        Arrays.fill(this.keys, 0, this.entries, null);
        Arrays.fill(this.values, 0, this.entries, null);
        Arrays.fill(this.table, -1);
        Arrays.fill(this.entriesTable, -1);
        Arrays.fill(this.nextTable, 0, this.entries, -1);
        Arrays.fill(this.hashTable, 0, this.entries, -1);
        Arrays.fill(this.insertionOrder, 0, this.entries, -1);
        Arrays.fill(this.removalOrder, 0, this.entries, -1);
        this.entries = 0;
        this.threshold = -2;
        this.loadFactor = -2;
        ++this.size;
    }

    @Override
    public Set<K> keySet() {
        Set<K> valuesView;
        Set<K> v1 = this.keySet;
        if (v1 == null) {
            valuesView = this.keySet = (Set<K>)(Set)new ValuesView();
            return valuesView;
        }
        valuesView = v1;
        return valuesView;
    }

    @Override
    public Set<V> values() {
        Set<V> entriesView;
        Set<V> v1 = this.valuesView;
        if (v1 == null) {
            entriesView = this.valuesView = (Set<V>)(Set)new EntriesView();
            return entriesView;
        }
        entriesView = v1;
        return entriesView;
    }

    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        Set<Map.Entry<K, V>> entrySetView;
        Set<Map.Entry<K, V>> v1 = this.entrySet;
        if (v1 == null) {
            entrySetView = this.entrySet = (Set<Map.Entry<K, V>>)(Set)new EntrySetView();
            return entrySetView;
        }
        entrySetView = v1;
        return entrySetView;
    }

    private final void writeObject(ObjectOutputStream param1) throws IOException {
        param1.defaultWriteObject();
        SerializationUtils.writeMap(this, param1);
    }

    private final void readObject(ObjectInputStream param1) throws IOException, ClassNotFoundException {
        param1.defaultReadObject();
        int v2 = SerializationUtils.readHeader(param1);
        this.init(16);
        SerializationUtils.readMap(this, param1, v2);
    }

    public final class HashEntry
    extends MapEntryPair<K, V> {
        @NullableDecl
        public final K key;
        public int index;

        public HashEntry(int param2) {
            this.key = CompactHashMap.this.keys[param2];
            this.index = param2;
        }

        public final void writeObject() {
            if (this.index == -1 || this.index > CompactHashMap.this.entries || !ObjectEquality.equal(CompactHashMap.this.keys[this.index], this.key)) {
                this.index = CompactHashMap.this.hash(this.key);
            }
        }

        @Override
        public K getKey() {
            return this.key;
        }

        @Override
        @NullableDecl
        public V getValue() {
            V v;
            this.writeObject();
            if (this.index == -1) {
                v = null;
                return v;
            }
            v = CompactHashMap.this.values[this.index];
            return v;
        }

        @Override
        public V setValue(V param1) {
            this.writeObject();
            if (this.index == -1) {
                return CompactHashMap.this.put(this.key, param1);
            }
            var v2 = CompactHashMap.this.values[this.index];
            if (ObjectEquality.equal(v2, param1)) {
                return param1;
            }
            CompactHashMap.this.insertEntry(this.index, param1, false);
            return v2;
        }
    }

    public final class EntrySetView
    extends KeySetView<K, V, Map.Entry<K, V>> {
        public EntrySetView() {
            super(CompactHashMap.this);
        }

        @Override
        public boolean contains(@NullableDecl Object param1) {
            if (!(param1 instanceof Map.Entry)) return false;
            Map.Entry v2 = (Map.Entry)param1;
            var v3 = v2.getKey();
            var v4 = v2.getValue();
            int v5 = CompactHashMap.this.hash(v3);
            if (v5 == -1) return false;
            if (!ObjectEquality.equal(v4, CompactHashMap.this.values[v5])) return false;
            return true;
        }

        @Override
        public boolean remove(@NullableDecl Object param1) {
            if (param1 instanceof Map.Entry) {
                Map.Entry v2 = (Map.Entry)param1;
                var v3 = v2.getKey();
                var v4 = v2.getValue();
                int v5 = HashMixers.hash(v3);
                int v6 = CompactHashMap.this.indexOfWithHash(v3, v5);
                if (v6 != -1 && ObjectEquality.equal(v4, CompactHashMap.this.values[v6])) {
                    CompactHashMap.this.unlinkEntry(v6, v5);
                    return true;
                }
            }
            return false;
        }

        @Override
        public final Map.Entry<K, V> entryAt(int param1) {
            return new HashEntry(param1);
        }
    }

    public final class EntriesView
    extends KeySetView<K, V, V> {
        public EntriesView() {
            super(CompactHashMap.this);
        }

        @Override
        public final V entryAt(int param1) {
            return CompactHashMap.this.values[param1];
        }

        @Override
        public boolean contains(@NullableDecl Object param1) {
            return CompactHashMap.this.containsValue(param1);
        }

        @Override
        public boolean remove(@NullableDecl Object param1) {
            int v2 = HashMixers.hash(param1);
            int v3 = CompactHashMap.this.removeEntryByObject(param1, v2);
            if (v3 != -1) {
                CompactHashMap.this.writeOrder(v3, v2);
                return true;
            }
            return false;
        }
    }

    public final class ValuesView
    extends KeySetView<K, V, K> {
        public ValuesView() {
            super(CompactHashMap.this);
        }

        @Override
        public final K entryAt(int param1) {
            return CompactHashMap.this.keys[param1];
        }

        @Override
        public boolean contains(@NullableDecl Object param1) {
            return CompactHashMap.this.containsKey(param1);
        }

        @Override
        public boolean remove(@NullableDecl Object param1) {
            int v2 = HashMixers.hash(param1);
            int v3 = CompactHashMap.this.indexOfWithHash(param1, v2);
            if (v3 != -1) {
                CompactHashMap.this.unlinkEntry(v3, v2);
                return true;
            }
            return false;
        }
    }

    public static abstract class KeySetView<K, V, T>
    extends AbstractSet<T> {
        public final CompactHashMap<K, V> map;

        public KeySetView(CompactHashMap<K, V> param1) {
            this.map = param1;
        }

        public abstract T entryAt(int var1);

        @Override
        public Iterator<T> iterator() {
            return new Iterator<T>(){
                private int expectedModCount;
                private int index;
                private int lastIndex;
                private int remaining;
                {
                    this.expectedModCount = KeySetView.this.map.threshold;
                    this.index = -1;
                    this.lastIndex = KeySetView.this.map.size;
                    this.remaining = KeySetView.this.map.entries;
                }

                private final void remove2() {
                    if (KeySetView.this.map.size != this.lastIndex) {
                        throw new ConcurrentModificationException();
                    }
                }

                @Override
                public boolean hasNext() {
                    this.remove2();
                    if (this.expectedModCount == -2) return false;
                    if (this.remaining <= 0) return false;
                    return true;
                }

                @Override
                public T next() {
                    if (!this.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    var v1 = KeySetView.this.entryAt(this.expectedModCount);
                    this.index = this.expectedModCount;
                    this.expectedModCount = KeySetView.this.map.removalOrder[this.expectedModCount];
                    --this.remaining;
                    return v1;
                }

                @Override
                public void remove() {
                    this.remove2();
                    Preconditions5.checkState(this.index != -1);
                    KeySetView.this.map.clearEntry(this.index);
                    if (this.expectedModCount == KeySetView.this.map.entries) {
                        this.expectedModCount = this.index;
                    }
                    this.index = -1;
                    this.lastIndex = KeySetView.this.map.size;
                }
            };
        }

        @Override
        public int size() {
            return this.map.entries;
        }

        @Override
        public void clear() {
            this.map.clear();
        }
    }
}

