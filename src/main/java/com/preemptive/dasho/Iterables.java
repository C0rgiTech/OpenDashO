package com.preemptive.dasho;

import com.preemptive.dasho.FluentIterable;
import com.preemptive.dasho.Function;
import com.preemptive.dasho.Iterators;
import com.preemptive.dasho.Lists;
import com.preemptive.dasho.Preconditions;
import com.preemptive.dasho.Predicate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public final class Iterables {
    public static int size(Iterable<?> param0) {
        int n;
        if (param0 instanceof Collection) {
            n = ((Collection)param0).size();
            return n;
        }
        n = Iterators.size(param0.iterator());
        return n;
    }

    public static String toString(Iterable<?> param0) {
        return Iterators.toString(param0.iterator());
    }

    public static Object[] toArray(Iterable<?> param0) {
        return Iterables.toCollection(param0).toArray();
    }

    private static <E> Collection<E> toCollection(Iterable<E> param0) {
        ArrayList<E> arrayList;
        if (param0 instanceof Collection) {
            arrayList = (ArrayList<E>)param0;
            return arrayList;
        }
        arrayList = Lists.newArrayListFromIterator(param0.iterator());
        return arrayList;
    }

    public static <T> Iterable<T> concat(Iterable<? extends T> param0, Iterable<? extends T> param1) {
        return FluentIterable.concatPair(param0, param1);
    }

    public static <T> Iterable<T> concatAll(Iterable<? extends Iterable<? extends T>> param0) {
        return FluentIterable.wrap(param0);
    }

    public static <T> boolean any(Iterable<T> param0, Predicate<? super T> param1) {
        return Iterators.anyMatch(param0.iterator(), param1);
    }

    public static <F, T> Iterable<T> transform(final Iterable<F> param0, final Function<? super F, ? extends T> param1) {
        Preconditions.checkNotNull(param0);
        Preconditions.checkNotNull(param1);
        return new FluentIterable<T>(){

            @Override
            public Iterator<T> iterator() {
                return Iterators.transform(param0.iterator(), param1);
            }
        };
    }

    @NullableDecl
    public static <T> T getLastOrDefault(Iterable<? extends T> param0, @NullableDecl T param1) {
        return Iterators.getNextOrDefault(param0.iterator(), param1);
    }

    public static <T> T getLast(Iterable<T> param0) {
        if (param0 instanceof List) {
            List v1 = (List)param0;
            if (v1.isEmpty()) {
                throw new NoSuchElementException();
            }
            return (T)Iterables.lastElement(v1);
        }
        return Iterators.getOnlyElement(param0.iterator());
    }

    private static <T> T lastElement(List<T> param0) {
        return param0.get(param0.size() - 1);
    }

    public static <T> Iterable<T> limit(final Iterable<T> param0, final int param1) {
        Preconditions.checkNotNull(param0);
        Preconditions.checkStateWithError(param1 >= 0, "limit is negative");
        return new FluentIterable<T>(){

            @Override
            public Iterator<T> iterator() {
                return Iterators.limit(param0.iterator(), param1);
            }
        };
    }

    public static boolean isEmpty(Iterable<?> param0) {
        if (param0 instanceof Collection) {
            return ((Collection)param0).isEmpty();
        }
        if (param0.iterator().hasNext()) return false;
        return true;
    }

    public static <T> Function<Iterable<? extends T>, Iterator<? extends T>> iteratorFunction() {
        return new Function<Iterable<? extends T>, Iterator<? extends T>>(){

            @Override
            public Iterator<? extends T> apply(Iterable<? extends T> param1) {
                return param1.iterator();
            }
        };
    }
}

