package com.preemptive.dasho;

import com.preemptive.dasho.ContiguousSet;
import com.preemptive.dasho.HashHelper;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Ordering;
import com.preemptive.dasho.Predicate;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.SortedSet;

public class IterableComparisonUtils {
    public static <T> int indexOf(@NonNull Iterable<T> param0, @NonNull Predicate<? super T> param1) {
        int v2 = 0;
        int v3 = -1;
        Iterator<? extends T> v4 = param0.iterator();
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v2;
            }
            if (!v4.hasNext()) {
                return v3;
            }
            T v5 = v4.next();
            if (!param1.test(v5)) continue;
            v3 = v2;
        }
    }

    public static <T extends Comparable<? super T>> int compareCollections(@NonNull Collection<? extends T> param0, @NonNull Collection<? extends T> param1) {
        Comparable v5;
        int v2 = HashHelper.compareInts(param0.size(), param1.size());
        if (v2 != 0) {
            return v2;
        }
        Iterator<? extends T> v3 = param1.iterator();
        Iterator<? extends T> v4 = param0.iterator();
        do {
            if (v4.hasNext()) continue;
            return 0;
        } while ((v2 = (v5 = (Comparable)v4.next()).compareTo(v3.next())) == 0);
        return v2;
    }

    public static <T> int compareWithComparator(@NonNull Comparator<? super T> param0, @NonNull Iterable<? extends T> param1, @NonNull Iterable<? extends T> param2) {
        T v6;
        T v5;
        int v7;
        Iterator<? extends T> v3 = param2.iterator();
        Iterator<? extends T> v4 = param1.iterator();
        do {
            if (v4.hasNext()) {
                v5 = v4.next();
                try {
                    v6 = v3.next();
                }
                catch (NoSuchElementException noSuchElementException) {
                    return 1;
                }
            } else {
                if (!v3.hasNext()) {
                    return 0;
                }
                return -1;
            }
        } while ((v7 = param0.compare(v5, v6)) == 0);
        return v7;
    }

    public static <T> boolean hasNaturalComparator(@NonNull Iterable<? extends T> param0) {
        if (!(param0 instanceof SortedSet)) return false;
        SortedSet v1 = (SortedSet)param0;
        Comparator v2 = v1.comparator();
        if (v2 == null) return true;
        if (!v2.equals(Ordering.natural())) return false;
        return true;
    }

    @NonNull
    private static <T> SortedSet<? extends T> toSortedSet(@NonNull Collection<? extends T> param0) {
        if (IterableComparisonUtils.hasNaturalComparator(param0)) {
            return (SortedSet)param0;
        }
        return ContiguousSet.copyOfCollection(param0);
    }

    public static <T extends Comparable<T>> int compareSortedCollections(@NonNull Collection<? extends T> param0, @NonNull Collection<? extends T> param1) {
        Comparable v5;
        int v2 = HashHelper.compareInts(param0.size(), param1.size());
        if (v2 != 0) {
            return v2;
        }
        IterableComparisonUtils.toSortedSet(param0);
        IterableComparisonUtils.toSortedSet(param1);
        Iterator<? extends T> v3 = param1.iterator();
        Iterator<? extends T> v4 = param0.iterator();
        do {
            if (v4.hasNext()) continue;
            return 0;
        } while ((v2 = (v5 = (Comparable)v4.next()).compareTo((Comparable)v3.next())) == 0);
        return v2;
    }
}

