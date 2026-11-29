package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;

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
