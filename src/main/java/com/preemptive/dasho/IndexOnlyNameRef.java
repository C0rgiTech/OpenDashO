package com.preemptive.dasho;

import com.preemptive.dasho.DebugPosition;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.NonNull;
import javax.annotation.Nullable;

public class IndexOnlyNameRef
extends DebugPosition {
    private final int poolIndex;

    public IndexOnlyNameRef(@NonNull DexInstructionReader param1) {
        this.poolIndex = param1.readShort();
    }

    @Override
    @Nullable
    public String getName() {
        return null;
    }

    @Override
    public int getPosition() {
        return this.poolIndex;
    }
}

