package com.preemptive.dasho;

import com.preemptive.dasho.CollectionFactory;
import com.preemptive.dasho.ContiguousSet;
import com.preemptive.dasho.ImmutableCollection;
import com.preemptive.dasho.ImmutableHashSet;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.ImmutableMap;
import com.preemptive.dasho.ImmutableSortedList;
import com.preemptive.dasho.MapEntrySetView;
import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.Preconditions;
import com.preemptive.dasho.Preconditions5;
import com.preemptive.dasho.SortedMapView;
import com.preemptive.dasho.UnmodifiableIterator;
import java.util.AbstractMap;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class ImmutableSortedMap<K, V>
extends SortedMapView<K, V>
implements NavigableMap<K, V> {
    private static final Comparator<Comparable> comparator = Ordering.natural();
    private static final ImmutableSortedMap<Comparable, Object> entrySet = new ImmutableSortedMap(ContiguousSet.createDescendingSet(Ordering.natural()), ImmutableList.asList2());
    private final transient ImmutableSortedList<K> entries;
    private final transient ImmutableList<V> keySet;
    private transient ImmutableSortedMap<K, V> descendingMap;
    private static final long serialVersionUID = 0L;

    public static <K, V> ImmutableSortedMap<K, V> withComparator(Comparator<? super K> param0) {
        if (Ordering.natural().equals(param0)) {
            return ImmutableSortedMap.createDescendingMap();
        }
        return new ImmutableSortedMap(ContiguousSet.createDescendingSet(param0), ImmutableList.asList2());
    }

    public static <K, V> ImmutableSortedMap<K, V> createDescendingMap() {
        return (ImmutableSortedMap<K, V>)(ImmutableSortedMap)entrySet;
    }

    private static <K, V> ImmutableSortedMap<K, V> createSubMap(Comparator<? super K> param0, K param1, V param2) {
        return new ImmutableSortedMap<K, V>(new ImmutableSortedList<K>(ImmutableList.ofOne(param1), Preconditions.checkNotNull(param0)), ImmutableList.ofOne(param2));
    }

    public ImmutableSortedMap(ImmutableSortedList<K> param1, ImmutableList<V> param2) {
        this(param1, param2, null);
    }

    public ImmutableSortedMap(ImmutableSortedList<K> param1, ImmutableList<V> param2, ImmutableSortedMap<K, V> param3) {
        this.entries = param1;
        this.keySet = param2;
        this.descendingMap = param3;
    }

    @Override
    public int size() {
        return this.keySet.size();
    }

    @Override
    public V get(@NullableDecl Object param1) {
        V v;
        int v2 = this.entries.indexOfElement(param1);
        if (v2 == -1) {
            v = null;
            return v;
        }
        v = (V)this.keySet.get(v2);
        return v;
    }

    @Override
    public final boolean isEmpty2() {
        if (this.entries.isEmpty()) return true;
        if (!this.keySet.isEmpty()) return false;
        return true;
    }

    @Override
    public ImmutableHashSet<Map.Entry<K, V>> entrySet() {
        return super.entrySet();
    }

    @Override
    public final ImmutableHashSet<Map.Entry<K, V>> entrySet2() {
        if (this.isEmpty()) {
            return ImmutableHashSet.emptySet();
        }
        return new DescendingMap();
    }

    @Override
   public ContiguousSet<K> keySet() {
      return this.entries;
   }

    @Override
   public final ImmutableHashSet<K> keySet2() {
      throw new AssertionError("should never be called");
   }

    @Override
   public ImmutableCollection<V> values() {
      return this.keySet;
   }

    @Override
   public final ImmutableCollection<V> values2() {
      throw new AssertionError("should never be called");
   }

    @Override
   public Comparator<? super K> comparator() {
      return this.keySet().comparator();
   }

    @Override
   public K firstKey() {
      return this.keySet().first();
   }

    @Override
   public K lastKey() {
      return this.keySet().last();
   }

   private final ImmutableSortedMap<K, V> createSubmap(int param1, int param2) {
      if (param1 == 0 && param2 == this.size()) {
         return this;
      } else {
         return param1 == param2
            ? withComparator(this.comparator())
            : new ImmutableSortedMap<>(this.entries.subList(param1, param2), this.keySet.subList(param1, param2));
      }
   }

    @Override
   public ImmutableSortedMap<K, V> headMap(K param1) {
      return this.headMap((K)param1, false);
   }

    @Override
   public ImmutableSortedMap<K, V> headMap(K param1, boolean param2) {
      return this.createSubmap(0, this.entries.countOf(Preconditions.checkNotNull((K)param1), param2));
   }

    @Override
   public ImmutableSortedMap<K, V> subMap(K param1, K param2) {
      return this.subMap((K)param1, true, (K)param2, false);
   }

    @Override
   public ImmutableSortedMap<K, V> subMap(K param1, boolean param2, K param3, boolean param4) {
      Preconditions.checkNotNull(param1);
      Preconditions.checkNotNull(param3);
      Preconditions.checkArgumentWithTwoTemplates(this.comparator().compare((K)param1, (K)param3) <= 0, "expected fromKey <= toKey but %s > %s", param1, param3);
      return this.headMap((K)param3, param4).tailMap((K)param1, param2);
   }

    @Override
   public ImmutableSortedMap<K, V> tailMap(K param1) {
      return this.tailMap((K)param1, true);
   }

    @Override
   public ImmutableSortedMap<K, V> tailMap(K param1, boolean param2) {
      return this.createSubmap(this.entries.binarySearch(Preconditions.checkNotNull((K)param1), param2), this.size());
   }

    @Override
    public Map.Entry<K, V> lowerEntry(K param1) {
        return ((ImmutableSortedMap<K, V>)this.headMap(param1, false)).lastEntry();
    }

    @Override
   public K lowerKey(K param1) {
      return CollectionFactory.getValue(this.lowerEntry((K)param1));
   }

    @Override
    public Map.Entry<K, V> floorEntry(K param1) {
        return ((ImmutableSortedMap<K, V>)this.headMap(param1, true)).lastEntry();
    }

    @Override
   public K floorKey(K param1) {
      return CollectionFactory.getValue(this.floorEntry((K)param1));
   }

    @Override
    public Map.Entry<K, V> ceilingEntry(K param1) {
        return ((ImmutableSortedMap<K, V>)this.tailMap(param1, true)).firstEntry();
    }

    @Override
   public K ceilingKey(K param1) {
      return CollectionFactory.getValue(this.ceilingEntry((K)param1));
   }

    @Override
    public Map.Entry<K, V> higherEntry(K param1) {
        return ((ImmutableSortedMap<K, V>)this.tailMap(param1, false)).firstEntry();
    }

    @Override
   public K higherKey(K param1) {
      return CollectionFactory.getValue(this.higherEntry((K)param1));
   }

    @Override
    public Map.Entry<K, V> firstEntry() {
        if (this.isEmpty()) {
            return null;
        }
        Map.Entry entry = (Map.Entry)((ImmutableHashSet)this.entrySet()).asList().get(0);
        return entry;
    }

    @Override
    public Map.Entry<K, V> lastEntry() {
        if (this.isEmpty()) {
            return null;
        }
        Map.Entry entry = (Map.Entry)((ImmutableHashSet)this.entrySet()).asList().get(this.size() - 1);
        return entry;
    }

    @Override
    @Deprecated
    public final Map.Entry<K, V> pollFirstEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
    @Deprecated
    public final Map.Entry<K, V> pollLastEntry() {
        throw new UnsupportedOperationException();
    }

    @Override
   public ImmutableSortedMap<K, V> descendingMap() {
      var v1 = this.descendingMap;
      if (v1 == null) {
         return this.isEmpty()
            ? withComparator(Ordering.from(this.comparator()).reversed())
            : new ImmutableSortedMap<>((ImmutableSortedList<K>)this.entries.descendingSet(), this.keySet.reverse(), this);
      } else {
         return v1;
      }
   }

    @Override
   public ContiguousSet<K> navigableKeySet() {
      return this.entries;
   }

    @Override
   public ContiguousSet<K> descendingKeySet() {
      return this.entries.descendingSet();
   }

    @Override
   public final Object writeReplace() {
      return new ImmutableSortedMap.EntrySetView2(this);
   }

    public static /* synthetic */ ImmutableSortedMap fromEntries(Comparator param0, Object param1, Object param2) {
        return ImmutableSortedMap.createSubMap(param0, param1, param2);
    }

    private class DescendingMap
    extends MapEntrySetView<K, V> {
        @Override
        public UnmodifiableIterator<Map.Entry<K, V>> iterator() {
            return new UnmodifiableIterator<Map.Entry<K, V>>(){
                private final UnmodifiableIterator<K> keys = ImmutableSortedMap.this.entries.descendingIterator();

                @Override
                public boolean hasNext() {
                    return this.keys.hasNext();
                }

                @Override
                public Map.Entry<K, V> next() {
                    K v2 = this.keys.next();
                    return new AbstractMap.SimpleImmutableEntry<K, V>(v2, ImmutableSortedMap.this.get(v2));
                }
            };
        }

        @Override
        public final ImmutableMap<K, V> entrySet() {
            return ImmutableSortedMap.this;
        }
    }

    private static class EntrySetView2
    extends ImmutableMap.SerializedForm {
        private final Comparator<Object> comparator;
        private static final long serialVersionUID = 0L;

        public EntrySetView2(ImmutableSortedMap<?, ?> param1) {
            super(param1);
            this.comparator = (Comparator<Object>)(Comparator)param1.comparator();
        }

        @Override
        public final Object readResolve() {
            SortedEntrySet v1 = new SortedEntrySet(this.comparator);
            return v1.getMap();
        }
    }

    public static class SortedEntrySet<K, V>
    extends ImmutableMap.Builder<K, V> {
        private transient Object[] keys;
        private transient Object[] values;
        private transient int x;
        private final Comparator<? super K> comparator;

        public SortedEntrySet(Comparator<? super K> param1) {
            this(param1, 4);
        }

        private SortedEntrySet(Comparator<? super K> param1, int param2) {
            this.comparator = Preconditions.checkNotNull(param1);
            this.keys = new Object[param2];
            this.values = new Object[param2];
        }

        private final void init(int param1) {
            if (param1 > this.keys.length) {
                int v2 = ImmutableCollection.Builder.expandedCapacity(this.keys.length, param1);
                this.keys = Arrays.copyOf(this.keys, v2);
                this.values = Arrays.copyOf(this.values, v2);
            }
        }

        public SortedEntrySet<K, V> createEntry(K param1, V param2) {
            this.init(this.x + 1);
            Preconditions5.checkEntryNotNull(param1, param2);
            this.keys[this.x] = param1;
            this.values[this.x] = param2;
            ++this.x;
            return this;
        }

      public ImmutableSortedMap<K, V> getMap() {
         switch (this.x) {
            case 0:
               return ImmutableSortedMap.withComparator(this.comparator);
            case 1:
               return ImmutableSortedMap.createSubMap(this.comparator, (K)this.keys[0], (V)this.values[0]);
            default:
               var v1 = Arrays.copyOf(this.keys, this.x);
               Arrays.sort(v1, (Comparator)this.comparator);
               var v2 = new Object[this.x];

               for (int v3 = 0; v3 < this.x; v3++) {
                  if (v3 > 0 && this.comparator.compare((K)v1[v3 - 1], (K)v1[v3]) == 0) {
                     throw new IllegalArgumentException("keys required to be distinct but compared as equal: " + v1[v3 - 1] + " and " + v1[v3]);
                  }

                  int v4 = Arrays.binarySearch(v1, this.keys[v3], (Comparator)this.comparator);
                  v2[v4] = this.values[v3];
               }

               return new ImmutableSortedMap<>(new ImmutableSortedList<>(ImmutableList.constructList(v1), this.comparator), ImmutableList.constructList(v2));
         }
      }
    }
}

