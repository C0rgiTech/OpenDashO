package com.preemptive.dasho;

import com.preemptive.dasho.AbstractChoiceElement;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.IndexedTypeItem;
import com.preemptive.dasho.MethodHandleValue2;
import com.preemptive.dasho.NonNull;

public class IndexedTypeExpression
extends AbstractChoiceElement {
    @NonNull
    public final DexFileReader constantPool;
    private final int index;

    public IndexedTypeExpression(@NonNull DexFileReader param1, @NonNull DexInstructionReader param2, int param3) {
        this.constantPool = param1;
        this.index = param2.readUnsignedShortAt(param3 + 1);
    }

    @Override
    @NonNull
    public IndexedTypeItem getMethodHandle() {
        return new MethodHandleValue2(this.constantPool, this.index);
    }
}

