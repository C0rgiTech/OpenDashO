package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;

public class MethodRefExpression
extends AbstractRefElement {
    @NonNull
    public final DexFileReader constantPool;
    private final int index;

    public MethodRefExpression(@NonNull DexFileReader param1, @NonNull DexInstructionReader param2, int param3) {
        this.constantPool = param1;
        this.index = param2.readUnsignedShortAt(param3 + 1);
    }

    @Override
    @NonNull
    public FieldReference2 getFieldReference() {
        return new PooledNameEntry(this.constantPool, this.index);
    }
}
