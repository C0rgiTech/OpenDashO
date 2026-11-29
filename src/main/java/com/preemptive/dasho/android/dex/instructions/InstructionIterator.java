package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexBuffer2;
import com.preemptive.dasho.android.dex.DexInstructionReader;
import com.preemptive.dasho.annotations.NonNull;
import java.util.Iterator;
import java.util.NoSuchElementException;

public abstract class InstructionIterator<T>
implements Iterator<T> {
    @NonNull
    private final DexInstructionReader code;
    public final int currentIndex;
    private int nextIndex;

    public InstructionIterator(@NonNull DexBuffer2 param1, int param2, int param3) {
        this.code = param1.sliceAt(param2);
        this.currentIndex = param3;
    }

    public InstructionIterator(@NonNull DexInstructionReader param1, int param2) {
        this.code = param1;
        this.currentIndex = param2;
    }

    public abstract T getElementAt(@NonNull DexInstructionReader var1, int var2);

    @Override
    public boolean hasNext() {
        if (this.nextIndex >= this.currentIndex) return false;
        return true;
    }

    @Override
    public T next() {
        if (this.nextIndex >= this.currentIndex) {
            throw new NoSuchElementException();
        }
        return this.getElementAt(this.code, this.nextIndex++);
    }

    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }
}
