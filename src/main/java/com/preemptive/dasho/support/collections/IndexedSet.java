package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.annotations.NonNull;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.NoSuchElementException;

public abstract class IndexedSet<T>
extends AbstractSet<T> {
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>(){
            public int index = 0;

            @Override
            public boolean hasNext() {
                if (this.index >= IndexedSet.this.size()) return false;
                return true;
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

            @Override
            public T next() {
                if (!this.hasNext()) {
                    throw new NoSuchElementException();
                }
                return IndexedSet.this.get(this.index++);
            }
        };
    }

    @NonNull
    public abstract T get(int var1);
}
