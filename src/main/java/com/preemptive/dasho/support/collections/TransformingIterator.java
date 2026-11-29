package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.validation.Preconditions;
import java.util.Iterator;

public abstract class TransformingIterator<F, T>
implements Iterator<T> {
    public final Iterator<? extends F> delegateIterator;

    public TransformingIterator(Iterator<? extends F> param1) {
        this.delegateIterator = Preconditions.checkNotNull(param1);
    }

    public abstract T apply(F var1);

    @Override
    public final boolean hasNext() {
        return this.delegateIterator.hasNext();
    }

    @Override
    public final T next() {
        return this.apply(this.delegateIterator.next());
    }

    @Override
    public final void remove() {
        this.delegateIterator.remove();
    }
}
