package com.preemptive.dasho;

import com.preemptive.dasho.Function;
import com.preemptive.dasho.Iterables;
import com.preemptive.dasho.Iterators;
import com.preemptive.dasho.Optional;
import com.preemptive.dasho.Preconditions;
import com.preemptive.dasho.SubListView2;
import java.util.Iterator;

public abstract class FluentIterable<E>
implements Iterable<E> {
    private final Optional<Iterable<E>> iterables;

    public FluentIterable() {
        this.iterables = Optional.absent();
    }

    public FluentIterable(Iterable<E> param1) {
        Preconditions.checkNotNull(param1);
        this.iterables = Optional.fromNullable(this != param1 ? param1 : null);
    }

    private final Iterable<E> getIterable() {
        return this.iterables.createObject(this);
    }

    public static <E> FluentIterable<E> createmy(final Iterable<E> param0) {
        FluentIterable fluentIterable;
        if (param0 instanceof FluentIterable) {
            fluentIterable = (FluentIterable)param0;
            return fluentIterable;
        }
        fluentIterable = new FluentIterable<E>(param0){

            @Override
            public Iterator<E> iterator() {
                return param0.iterator();
            }
        };
        return fluentIterable;
    }

    public static <T> FluentIterable<T> concatPair(Iterable<? extends T> param0, Iterable<? extends T> param1) {
        return FluentIterable.concat(param0, param1);
    }

    public static <T> FluentIterable<T> wrap(final Iterable<? extends Iterable<? extends T>> param0) {
        Preconditions.checkNotNull(param0);
        return new FluentIterable<T>(){

            @Override
            public Iterator<T> iterator() {
                return Iterators.cycle(Iterators.transform(param0.iterator(), Iterables.iteratorFunction()));
            }
        };
    }

    private static <T> FluentIterable<T> concat(final Iterable<? extends T> ... param0) {
        int v1 = param0.length;
        for (int v2 = 0; v2 < v1; ++v2) {
            Iterable<? extends T> v3 = param0[v2];
            Preconditions.checkNotNull(v3);
        }
        return new FluentIterable<T>(){

            @Override
            public Iterator<T> iterator() {
                return Iterators.cycle(new SubListView2<Iterator<? extends T>>(param0.length){

                    public Iterator<? extends T> get(int param1) {
                        return param0[param1].iterator();
                    }
                });
            }
        };
    }

    public String toString() {
        return Iterables.toString(this.getIterable());
    }

    public final <T> FluentIterable<T> filter(Function<? super E, T> param1) {
        return FluentIterable.createmy(Iterables.transform(this.getIterable(), param1));
    }

    public final FluentIterable<E> limit(int param1) {
        return FluentIterable.createmy(Iterables.limit(this.getIterable(), param1));
    }
}

