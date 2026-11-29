package com.preemptive.dasho;

import com.preemptive.dasho.BaseStringReference;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.NonNull;

public class FieldNameEntry
extends BaseStringReference {
    @NonNull
    public final DexFileReader constantPool;
    public final int nameIndex;

    public FieldNameEntry(@NonNull DexFileReader param1, int param2) {
        this.constantPool = param1;
        this.nameIndex = param2;
    }

    @Override
    @NonNull
    public String getName() {
        return (String)this.constantPool.getMethodIds().get(this.nameIndex);
    }
}

