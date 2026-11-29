package com.preemptive.dasho;

import com.preemptive.dasho.BuilderDebugItem;
import com.preemptive.dasho.InstructionDebugItem;
import javax.annotation.Nullable;

public class SimpleInstructionDebugItem
extends BuilderDebugItem
implements InstructionDebugItem {
    private final int offset;

    public SimpleInstructionDebugItem(int param1) {
        this.offset = param1;
    }

    @Override
    public int getInstructionOffset() {
        return this.offset;
    }

    @Override
    @Nullable
    public String getOwner() {
        return null;
    }

    @Override
    @Nullable
    public String getName() {
        return null;
    }

    @Override
    @Nullable
    public String getDescriptor() {
        return null;
    }

    @Override
    public int getDebugItemType() {
        return 6;
    }
}

