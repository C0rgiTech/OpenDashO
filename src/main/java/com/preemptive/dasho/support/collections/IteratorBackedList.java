package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.logging.UnsupportedListIterator;
import java.util.AbstractSequentialList;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import javax.annotation.Nullable;

public abstract class IteratorBackedList<T>
extends AbstractSequentialList<T> {
    @NonNull
    private final Iterator<T> advanceIterator(int param1) {
        if (param1 < 0) {
            throw new NoSuchElementException();
        }
        Iterator<T> v2 = this.iterator();
        int v3 = 0;
        while (v3 < param1) {
            v2.next();
            ++v3;
        }
        return v2;
    }

    @Override
    @NonNull
    public abstract Iterator<T> iterator();

    @Override
    @NonNull
    public ListIterator<T> listIterator(final int param1) {
        Iterator<T> v2;
        try {
            v2 = this.advanceIterator(param1);
        }
        catch (NoSuchElementException noSuchElementException) {
            throw new IndexOutOfBoundsException();
        }
        return new UnsupportedListIterator<T>(){
            private int currentIndex;
            @Nullable
            private Iterator<T> currentIterator;
            {
                this.currentIndex = param1 - 1;
                this.currentIterator = v2;
            }

            @NonNull
            private final Iterator<T> obtainIterator() {
                if (this.currentIterator != null) return this.currentIterator;
                try {
                    this.currentIterator = IteratorBackedList.this.advanceIterator(this.currentIndex + 1);
                    return this.currentIterator;
                }
                catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                    throw new NoSuchElementException();
                }
            }

            @Override
            public boolean hasNext() {
                return this.obtainIterator().hasNext();
            }

            @Override
            public boolean hasPrevious() {
                if (this.currentIndex < 0) return false;
                return true;
            }

            @Override
            public T next() {
                var v1 = this.obtainIterator().next();
                ++this.currentIndex;
                return v1;
            }

            @Override
            public int nextIndex() {
                return this.currentIndex + 1;
            }

            @Override
            public T previous() {
                this.currentIterator = null;
                try {
                    int n = this.currentIndex;
                    this.currentIndex = n - 1;
                    return IteratorBackedList.this.advanceIterator(n).next();
                }
                catch (IndexOutOfBoundsException indexOutOfBoundsException) {
                    throw new NoSuchElementException();
                }
            }

            @Override
            public int previousIndex() {
                return this.currentIndex;
            }

            @Override
            public void add(T param1) {
                throw new UnsupportedOperationException();
            }
        };
    }

    @Override
    @NonNull
    public ListIterator<T> listIterator() {
        return this.listIterator(0);
    }
}
