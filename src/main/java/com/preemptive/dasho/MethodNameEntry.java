package com.preemptive.dasho;

import com.preemptive.dasho.BaseCharSequenceReference;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.NonNull;

public class MethodNameEntry
extends BaseCharSequenceReference {
    @NonNull
    public final DexFileReader constantPool;
    public final int nameIndex;

    public MethodNameEntry(@NonNull DexFileReader param1, int param2) {
        this.constantPool = param1;
        this.nameIndex = param2;
    }

    @Override
    @NonNull
    public String getClassName() {
        return (String)this.constantPool.getFieldIds().get(this.nameIndex);
    }
}

