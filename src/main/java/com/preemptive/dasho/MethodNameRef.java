package com.preemptive.dasho;

import com.preemptive.dasho.AbstractValueElement;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.NonNull;

public class MethodNameRef
extends AbstractValueElement {
    @NonNull
    public final DexFileReader constantPool;
    private final int nameIndex;

    public MethodNameRef(@NonNull DexFileReader param1, @NonNull DexInstructionReader param2, int param3) {
        this.constantPool = param1;
        this.nameIndex = param2.readUnsignedShortAt(param3 + 1);
    }

    @Override
    @NonNull
    public String getString() {
        return (String)this.constantPool.getFieldIds().get(this.nameIndex);
    }
}

