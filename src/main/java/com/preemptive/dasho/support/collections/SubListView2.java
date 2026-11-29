package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.android.dex.ImmutableListIterator;
import com.preemptive.dasho.support.validation.Preconditions;
import java.util.NoSuchElementException;

public abstract class SubListView2<E>
extends ImmutableListIterator<E> {
    private final int fromIndex;
    private int toIndex;

    public abstract E get(int var1);

    public SubListView2(int param1) {
        this(param1, 0);
    }

    public SubListView2(int param1, int param2) {
        Preconditions.checkPositionIndex(param2, param1);
        this.fromIndex = param1;
        this.toIndex = param2;
    }

    @Override
    public final boolean hasNext() {
        if (this.toIndex >= this.fromIndex) return false;
        return true;
    }

    @Override
    public final E next() {
        if (!this.hasNext()) {
            throw new NoSuchElementException();
        }
        return this.get(this.toIndex++);
    }

    @Override
    public final int nextIndex() {
        return this.toIndex;
    }

    @Override
    public final boolean hasPrevious() {
        if (this.toIndex <= 0) return false;
        return true;
    }

    @Override
    public final E previous() {
        if (!this.hasPrevious()) {
            throw new NoSuchElementException();
        }
        return this.get(--this.toIndex);
    }

    @Override
    public final int previousIndex() {
        return this.toIndex - 1;
    }
}
