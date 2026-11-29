package com.preemptive.dasho;

import com.preemptive.dasho.BaseFieldReference;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.NonNull;

public class PooledNameEntry
extends BaseFieldReference {
    @NonNull
    public final DexFileReader stringPool;
    private final int poolIndex;

    public PooledNameEntry(@NonNull DexFileReader param1, int param2) {
        this.stringPool = param1;
        this.poolIndex = param2;
    }

    @Override
    @NonNull
    public String getDefiningClass() {
        return (String)this.stringPool.getMethodIds().get(this.stringPool.getTypeIds().readUshort(this.stringPool.getProtoIdOffsets().getOffset(this.poolIndex) + 0));
    }

    @Override
    @NonNull
    public String getName() {
        return (String)this.stringPool.getFieldIds().get(this.stringPool.getTypeIds().readSmallUint(this.stringPool.getProtoIdOffsets().getOffset(this.poolIndex) + 4));
    }

    @Override
    @NonNull
    public String getType() {
        return (String)this.stringPool.getMethodIds().get(this.stringPool.getTypeIds().readUshort(this.stringPool.getProtoIdOffsets().getOffset(this.poolIndex) + 2));
    }
}

