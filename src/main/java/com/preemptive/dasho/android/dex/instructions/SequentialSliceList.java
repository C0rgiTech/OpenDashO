package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexBuffer2;
import com.preemptive.dasho.android.dex.DexInstructionReader;
import com.preemptive.dasho.annotations.NonNull;
import java.util.AbstractSequentialList;

public abstract class SequentialSliceList<T>
extends AbstractSequentialList<T> {
    @NonNull
    private final DexBuffer2 reader;
    private final int offset;
    private final int size;

    public SequentialSliceList(@NonNull DexBuffer2 param1, int param2, int param3) {
        this.reader = param1;
        this.offset = param2;
        this.size = param3;
    }

    public abstract T get(@NonNull DexInstructionReader var1, int var2);

    @Override
    @NonNull
    public AbstractListIterator<T> listIterator() {
        return this.listIterator(0);
    }

    @Override
    public int size() {
        return this.size;
    }

    @Override
    @NonNull
    public AbstractListIterator<T> listIterator(int param1) {
        AbstractListIterator<T> v2 = new AbstractListIterator<T>(this.reader, this.offset, this.size){

            @Override
            public T getValue(@NonNull DexInstructionReader param1, int param2) {
                return SequentialSliceList.this.get(param1, param2);
            }

            @Override
            public void add(T param1) {
                throw new UnsupportedOperationException();
            }
        };
        for (int v3 = 0; v3 < param1; ++v3) {
            v2.next();
        }
        return v2;
    }
}
