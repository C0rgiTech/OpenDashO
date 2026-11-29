package com.preemptive.dasho;

import com.preemptive.dasho.DebugPosition;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.NonNull;

public class StackMapTypeInfo
extends DebugPosition {
    @NonNull
    private final DexFileReader typePool;
    private final int typeIndex;
    private final int frameOffset;

    public StackMapTypeInfo(@NonNull DexFileReader param1, @NonNull DexInstructionReader param2) {
        this.typePool = param1;
        this.typeIndex = param2.readShort();
        this.frameOffset = param2.readShort();
    }

    @Override
    @NonNull
    public String getName() {
        return (String)this.typePool.getMethodIds().get(this.typeIndex);
    }

    @Override
    public int getPosition() {
        return this.frameOffset;
    }
}

