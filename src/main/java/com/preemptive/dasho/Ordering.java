package com.preemptive.dasho;

import com.preemptive.dasho.CollectionFactory;
import com.preemptive.dasho.ComparatorOrdering;
import com.preemptive.dasho.Function;
import com.preemptive.dasho.FunctionOrdering;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.NaturalComparator;
import com.preemptive.dasho.ReverseOrdering;
import com.preemptive.dasho.UsingToStringOrdering;
import java.util.Comparator;
import java.util.Map;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public abstract class Ordering<T>
implements Comparator<T> {
    public static <C extends Comparable> Ordering<C> natural() {
        return (Ordering<C>)(Ordering)NaturalComparator.INSTANCE;
    }

    public static <T> Ordering<T> from(Comparator<T> param0) {
        return param0 instanceof Ordering ? (Ordering<T>)param0 : new ComparatorOrdering<T>(param0);
    }

    public static Ordering<Object> usingToString() {
        return UsingToStringOrdering.INSTANCE;
    }

    @Override
    public Ordering<T> reversed() {
        return new ReverseOrdering(this);
    }

    public <F> Ordering<F> onResultOf(Function<F, ? extends T> param1) {
        return new FunctionOrdering<F, T>(param1, this);
    }

    public final <T2 extends T> Ordering<Map.Entry<T2, ?>> byEntryKey() {
        return this.onResultOf(CollectionFactory.newComparator());
    }

    @Override
    public abstract int compare(@NullableDecl T var1, @NullableDecl T var2);

    public <E extends T> ImmutableList<E> sortedCopy(Iterable<E> param1) {
        return ImmutableList.sortedCopyOf(this, param1);
    }
}

