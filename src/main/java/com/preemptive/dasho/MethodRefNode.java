package com.preemptive.dasho;

import com.preemptive.dasho.AbstractCollectionElement;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PooledNameEntry;

public class MethodRefNode
extends AbstractCollectionElement {
    @NonNull
    public final DexFileReader constantPool;
    private final int index;

    public MethodRefNode(@NonNull DexFileReader param1, @NonNull DexInstructionReader param2, int param3) {
        this.constantPool = param1;
        this.index = param2.readUnsignedShortAt(param3 + 1);
    }

    @Override
    @NonNull
    public FieldReference2 getFieldReference() {
        return new PooledNameEntry(this.constantPool, this.index);
    }
}

