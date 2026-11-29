package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexBuffer2;
import com.preemptive.dasho.android.dex.DexInstructionReader;
import com.preemptive.dasho.annotations.NonNull;
import java.util.AbstractSet;

public abstract class AbstractIntSet<T>
extends AbstractSet<T> {
    @NonNull
    private final DexBuffer2 table;
    private final int size;
    private final int modCount;

    public AbstractIntSet(@NonNull DexBuffer2 param1, int param2, int param3) {
        this.table = param1;
        this.size = param2;
        this.modCount = param3;
    }

    public abstract T getElementAt(@NonNull DexInstructionReader var1, int var2);

    @Override
    @NonNull
    public InstructionIterator<T> iterator() {
        return new InstructionIterator<T>(this.table, this.size, this.modCount){

            @Override
            public T getElementAt(@NonNull DexInstructionReader param1, int param2) {
                return AbstractIntSet.this.getElementAt(param1, param2);
            }
        };
    }

    @Override
    public int size() {
        return this.modCount;
    }
}
