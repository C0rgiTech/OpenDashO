package com.preemptive.dasho;

import com.preemptive.dasho.BuilderDebugItem;
import com.preemptive.dasho.LocalVariableDebugItem;
import javax.annotation.Nullable;

public class SimpleVariableDebugItem
extends BuilderDebugItem
implements LocalVariableDebugItem {
    private final int variableIndex;

    public SimpleVariableDebugItem(int param1) {
        this.variableIndex = param1;
    }

    @Override
    public int getVariableIndex() {
        return this.variableIndex;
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
        return 5;
    }
}

