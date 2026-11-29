package com.preemptive.dasho;

import com.preemptive.dasho.Iterators;
import com.preemptive.dasho.TransformingIterator;
import java.util.ListIterator;

public abstract class TransformingListIterator<F, T>
extends TransformingIterator<F, T>
implements ListIterator<T> {
    public TransformingListIterator(ListIterator<? extends F> param1) {
        super(param1);
    }

    private final ListIterator<? extends F> delegate() {
        return Iterators.toListIterator(this.delegateIterator);
    }

    @Override
    public final boolean hasPrevious() {
        return this.delegate().hasPrevious();
    }

    @Override
    public final T previous() {
        return (T)this.apply(this.delegate().previous());
    }

    @Override
    public final int nextIndex() {
        return this.delegate().nextIndex();
    }

    @Override
    public final int previousIndex() {
        return this.delegate().previousIndex();
    }

    @Override
    public void set(T param1) {
        throw new UnsupportedOperationException();
    }
    @Override
    public void add(T param1) {
        throw new UnsupportedOperationException();
    }

}

