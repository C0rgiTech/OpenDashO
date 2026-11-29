package com.preemptive.dasho;

import com.google.errorprone.annotations.concurrent.LazyInit;
import com.preemptive.dasho.ImmutableHashSet;
import com.preemptive.dasho.ImmutableList;
import com.preemptive.dasho.Iterators;
import com.preemptive.dasho.Preconditions;
import com.preemptive.dasho.UnmodifiableIterator;

public final class SingletonImmutableSet<E>
extends ImmutableHashSet<E> {
    public final transient E element;
    @LazyInit
    private transient int hashCode;

    public SingletonImmutableSet(E param1) {
        this.element = Preconditions.checkNotNull(param1);
    }

    public SingletonImmutableSet(E param1, int param2) {
        this.element = param1;
        this.hashCode = param2;
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public boolean contains(Object param1) {
        return this.element.equals(param1);
    }

    @Override
    public UnmodifiableIterator<E> iterator() {
        return Iterators.singletonIterator(this.element);
    }

    @Override
    public final boolean isEmpty() {
        return false;
    }

    @Override
    public final int copyInto(Object[] param1, int param2) {
        param1[param2] = this.element;
        return param2 + 1;
    }

    @Override
    public final int hashCode() {
        int v1 = this.hashCode;
        if (v1 == 0) {
            this.hashCode = v1 = this.element.hashCode();
        }
        return v1;
    }

    @Override
    public final boolean isHashCodeFast() {
        if (this.hashCode == 0) return false;
        return true;
    }

    @Override
    public String toString() {
        return '[' + this.element.toString() + ']';
    }
}

