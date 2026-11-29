package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.annotations.NonNull;
import java.util.AbstractList;

public abstract class AbstractIndexedList<T>
extends AbstractList<T> {
    public T get(int param1) {
        if (param1 < 0 || param1 >= this.size()) {
            throw new IndexOutOfBoundsException();
        }
        return this.getValue(param1);
    }

    @NonNull
    public abstract T getValue(int var1);
}
