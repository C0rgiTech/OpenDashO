package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexBuffer2;
import com.preemptive.dasho.android.dex.DexInstructionReader;
import com.preemptive.dasho.annotations.NonNull;
import java.util.ListIterator;
import java.util.NoSuchElementException;

public abstract class AbstractListIterator<T>
implements ListIterator<T> {
    @NonNull
    private DexInstructionReader<? extends DexBuffer2> list;
    public final int endIndex;
    private final int startIndex;
    private int nextIndex;

    public AbstractListIterator(@NonNull DexBuffer2 param1, int param2, int param3) {
        this.list = param1.sliceAt(param2);
        this.startIndex = param2;
        this.endIndex = param3;
    }

    public abstract T getValue(@NonNull DexInstructionReader<? extends DexBuffer2> var1, int var2);

    public int getNodeCount() {
        return this.list.readByte();
    }

    @Override
    public boolean hasNext() {
        if (this.nextIndex >= this.endIndex) return false;
        return true;
    }

    @Override
    public T next() {
        if (this.nextIndex >= this.endIndex) {
            throw new NoSuchElementException();
        }
        return this.getValue(this.list, this.nextIndex++);
    }

    @Override
    public boolean hasPrevious() {
        if (this.nextIndex <= 0) return false;
        return true;
    }

    @Override
    public T previous() {
        int v1 = this.nextIndex - 1;
        this.list.seek(this.startIndex);
        this.nextIndex = 0;
        while (this.nextIndex < v1) {
            this.getValue(this.list, this.nextIndex++);
        }
        return this.getValue(this.list, this.nextIndex++);
    }

    @Override
    public int nextIndex() {
        return this.nextIndex;
    }

    @Override
    public int previousIndex() {
        return this.nextIndex - 1;
    }

    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }

    public void set(T param1) {
        throw new UnsupportedOperationException();
    }
}
