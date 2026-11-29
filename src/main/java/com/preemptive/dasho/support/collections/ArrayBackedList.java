package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.android.dex.ImmutableList;
import com.preemptive.dasho.support.validation.Preconditions;

public class ArrayBackedList<E>
extends ImmutableList<E> {
    public static final ImmutableList<Object> EMPTY_INSTANCE = new ArrayBackedList<Object>(new Object[0], 0);
    public final transient Object[] elements;
    private final transient int elementCount;

    public ArrayBackedList(Object[] param1, int param2) {
        this.elements = param1;
        this.elementCount = param2;
    }

    @Override
    public int size() {
        return this.elementCount;
    }

    @Override
    public final boolean isEmpty() {
        return false;
    }

    @Override
    public final Object[] toArray2() {
        return this.elements;
    }

    @Override
    public final int getOffset() {
        return 0;
    }

    @Override
    public final int hashCode2() {
        return this.elementCount;
    }

    @Override
    public final int copyInto(Object[] param1, int param2) {
        System.arraycopy(this.elements, 0, param1, param2, this.elementCount);
        return param2 + this.elementCount;
    }

    public E get(int param1) {
        Preconditions.checkElementIndex(param1, this.elementCount);
        return (E)this.elements[param1];
    }
}
