package com.preemptive.dasho;

import com.preemptive.dasho.CollectionFactory;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.ImmutableMap;
import com.preemptive.dasho.ImmutableSortedList;
import com.preemptive.dasho.ImmutableSortedMap;
import com.preemptive.dasho.Lists;
import com.preemptive.dasho.Preconditions;
import com.preemptive.dasho.Range;
import com.preemptive.dasho.RangeBound;
import com.preemptive.dasho.RangeMap;
import com.preemptive.dasho.SortedListSearch;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public class RangeSetAdapter<K extends Comparable<?>, V>
implements RangeMap<K, V>,
Serializable {
    private static final RangeSetAdapter<Comparable<?>, Object> EMPTY = new RangeSetAdapter(ImmutableList.asList2(), ImmutableList.asList2());
    private final transient ImmutableList<Range<K>> ranges;
    private final transient ImmutableList<V> entries;
    private static final long serialVersionUID = 0L;

    public static <K extends Comparable<?>, V> RangeSetAdapter<K, V> canonicalize() {
        return (RangeSetAdapter<K, V>)(RangeSetAdapter<?, ?>)EMPTY;
    }

    public static <K extends Comparable<?>, V> RangeBuilder<K, V> builder() {
        return new RangeBuilder();
    }

    public RangeSetAdapter(ImmutableList<Range<K>> param1, ImmutableList<V> param2) {
        this.ranges = param1;
        this.entries = param2;
    }

    @Override
    @NullableDecl
    public V get(K param1) {
        int v2 = SortedListSearch.searchWithComparator(this.ranges, Range.lowerBoundFn(), RangeBound.aboveValue(param1), SortedListSearch.SearchKind.NEXT_LOWER, SortedListSearch.BoundKind.FIRST);
        if (v2 == -1) {
            return null;
        }
        Range v3 = (Range)this.ranges.get(v2);
        return v3.encloses(param1) ? (V)this.entries.get(v2) : null;
    }

    @Override
    public Map<Range<K>, V> asMapOfRanges() {
        return (Map<Range<K>, V>)(Map<?, ?>)this.getRanges();
    }

    public ImmutableMap<Range<K>, V> getRanges() {
        if (this.ranges.isEmpty()) {
            return ImmutableMap.creatett();
        }
        ImmutableSortedList v1 = new ImmutableSortedList(this.ranges, Range.upperBoundFn());
        return new ImmutableSortedMap(v1, this.entries);
    }

    @Override
    public int hashCode() {
        return this.getRanges().hashCode();
    }

    @Override
    public boolean equals(@NullableDecl Object param1) {
        if (param1 instanceof RangeMap) {
            RangeMap v2 = (RangeMap)param1;
            return this.getRanges().equals(v2.asMapOfRanges());
        }
        return false;
    }

    @Override
    public String toString() {
        return this.getRanges().toString();
    }

    public final Object writeReplace() {
        return new SerializedForm<K, V>(this.getRanges());
    }

    private static class SerializedForm<K extends Comparable<?>, V>
    implements Serializable {
        private final ImmutableMap<Range<K>, V> rangeMap;
        private static final long serialVersionUID = 0L;

        public SerializedForm(ImmutableMap<Range<K>, V> param1) {
            this.rangeMap = param1;
        }

        public final Object readResolve() {
            if (this.rangeMap.isEmpty()) {
                return RangeSetAdapter.canonicalize();
            }
            return this.readResolve2();
        }

        public final Object readResolve2() {
            RangeBuilder v1 = new RangeBuilder();
            for (Map.Entry v3 : this.rangeMap.entrySet()) {
                v1.addRange((Range)v3.getKey(), v3.getValue());
            }
            return v1.build();
        }
    }

    public static final class RangeBuilder<K extends Comparable<?>, V> {
        private final List<Map.Entry<Range<K>, V>> rangeList = Lists.newArrayList();

        public RangeBuilder<K, V> addRange(Range<K> param1, V param2) {
            Preconditions.checkNotNull(param1);
            Preconditions.checkNotNull(param2);
            Preconditions.checkArgumentWithTemplate(!param1.isEmpty(), "Range must not be empty, but was %s", param1);
            this.rangeList.add(CollectionFactory.mapEntry(param1, param2));
            return this;
        }

        public RangeSetAdapter<K, V> build() {
            Collections.sort(this.rangeList, (Ordering<Map.Entry<Range<K>, V>>)(Ordering<?>)Range.upperBoundFn().byEntryKey());
            ImmutableList.Builder v1 = new ImmutableList.Builder(this.rangeList.size());
            ImmutableList.Builder v2 = new ImmutableList.Builder(this.rangeList.size());
            for (int v3 = 0; v3 < this.rangeList.size(); ++v3) {
                Range<K> v5;
                Range<K> v4 = this.rangeList.get(v3).getKey();
                if (v3 > 0 && v4.isConnected(v5 = this.rangeList.get(v3 - 1).getKey()) && !v4.intersection(v5).isEmpty()) {
                    throw new IllegalArgumentException("Overlapping ranges: range " + v5 + " overlaps with entry " + v4);
                }
                v1.add(v4);
                v2.add(this.rangeList.get(v3).getValue());
            }
            return new RangeSetAdapter(v1.build(), v2.build());
        }
    }
}

