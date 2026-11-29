package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;

public class FieldNameRef
extends AbstractComparableElement {
    @NonNull
    public final DexFileReader constantPool;
    private final int nameIndex;

    public FieldNameRef(@NonNull DexFileReader param1, @NonNull DexInstructionReader param2, int param3) {
        this.constantPool = param1;
        this.nameIndex = param2.readUnsignedShortAt(param3 + 1);
    }

    @Override
    @NonNull
    public String getString() {
        return (String)this.constantPool.getMethodIds().get(this.nameIndex);
    }
}
