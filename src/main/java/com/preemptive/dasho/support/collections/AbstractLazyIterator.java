package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.validation.Preconditions;
import java.util.Iterator;
import java.util.NoSuchElementException;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public abstract class AbstractLazyIterator<T>
implements Iterator<T> {
    private LazyIteratorState state = LazyIteratorState.NOT_READY;
    @NullableDecl
    private T nextValue;

    public abstract T computeNextBridge();

    @NullableDecl
    public final T endOfData() {
        this.state = LazyIteratorState.DONE;
        return null;
    }

    @Override
   public final boolean hasNext() {
      Preconditions.checkState(this.state != AbstractLazyIterator.LazyIteratorState.FAILED);
      switch (this.state) {
         case READY:
            return true;
         case DONE:
            return false;
         default:
            return this.tryToComputeNext();
      }
   }

    private final boolean tryToComputeNext() {
        this.state = LazyIteratorState.FAILED;
        this.nextValue = this.computeNextBridge();
        if (this.state != LazyIteratorState.DONE) {
            this.state = LazyIteratorState.READY;
            return true;
        }
        return false;
    }

    @Override
    public final T next() {
        if (!this.hasNext()) {
            throw new NoSuchElementException();
        }
        this.state = LazyIteratorState.NOT_READY;
        T v1 = this.nextValue;
        this.nextValue = null;
        return v1;
    }

    @Override
    public final void remove() {
        throw new UnsupportedOperationException();
    }

    private static enum LazyIteratorState {
        READY,
        NOT_READY,
        DONE,
        FAILED;

    }
}
