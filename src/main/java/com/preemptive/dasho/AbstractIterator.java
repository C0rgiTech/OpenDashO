package com.preemptive.dasho;

import com.preemptive.dasho.Preconditions;
import com.preemptive.dasho.UnmodifiableIterator;
import java.util.NoSuchElementException;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;

public abstract class AbstractIterator<T>
extends UnmodifiableIterator<T> {
    private IteratorState state = IteratorState.NOT_READY;
    @NullableDecl
    private T nextValue;

    public abstract T computeNext();

    public final T endOfData() {
        this.state = IteratorState.DONE;
        return null;
    }

    @Override
   public final boolean hasNext() {
      Preconditions.checkState(this.state != AbstractIterator.IteratorState.FAILED);
      switch (this.state) {
         case DONE:
            return false;
         case READY:
            return true;
         default:
            return this.tryToComputeNext();
      }
   }

    private final boolean tryToComputeNext() {
        this.state = IteratorState.FAILED;
        this.nextValue = this.computeNext();
        if (this.state != IteratorState.DONE) {
            this.state = IteratorState.READY;
            return true;
        }
        return false;
    }

    @Override
    public final T next() {
        if (!this.hasNext()) {
            throw new NoSuchElementException();
        }
        this.state = IteratorState.NOT_READY;
        T v1 = this.nextValue;
        this.nextValue = null;
        return v1;
    }

    private static enum IteratorState {
        READY,
        NOT_READY,
        DONE,
        FAILED;

    }
}

