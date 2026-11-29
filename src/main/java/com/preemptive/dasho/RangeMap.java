package com.preemptive.dasho;

import com.preemptive.dasho.Range;
import java.util.Map;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public interface RangeMap<K extends Comparable, V> {
    @NullableDecl
    public V get(K var1);

    public Map<Range<K>, V> asMapOfRanges();

    public boolean equals(@NullableDecl Object var1);

    public int hashCode();

    public String toString();
}

