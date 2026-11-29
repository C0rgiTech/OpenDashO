package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.AbstractChoiceElement;
import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.android.dex.DexInstructionReader;
import com.preemptive.dasho.android.dex.IndexedTypeItem;
import com.preemptive.dasho.android.dex.MethodHandleValue2;
import com.preemptive.dasho.annotations.NonNull;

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
