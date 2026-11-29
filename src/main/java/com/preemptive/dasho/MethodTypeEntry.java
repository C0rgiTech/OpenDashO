package com.preemptive.dasho;

import com.preemptive.dasho.DebugItemReader;
import com.preemptive.dasho.LocalVariableDebugItem;
import com.preemptive.dasho.NonNull;
import javax.annotation.Nullable;

public class MethodTypeEntry
extends DebugItemReader
implements LocalVariableDebugItem {
    public final int tag;
    @Nullable
    public final String owner;
    @Nullable
    public final String name;
    @Nullable
    public final String descriptor;

    public MethodTypeEntry(int param1, int param2, @Nullable String param3, @Nullable String param4, @Nullable String param5) {
        super(param1);
        this.tag = param2;
        this.owner = param3;
        this.name = param4;
        this.descriptor = param5;
    }

    @NonNull
    public static MethodTypeEntry createFrom(@NonNull LocalVariableDebugItem param0) {
        if (param0 instanceof MethodTypeEntry) {
            return (MethodTypeEntry)param0;
        }
        return new MethodTypeEntry(param0.getCodeAddress(), param0.getVariableIndex(), param0.getName(), param0.getOwner(), param0.getDescriptor());
    }

    @Override
    public int getVariableIndex() {
        return this.tag;
    }

    @Override
    @Nullable
    public String getOwner() {
        return this.owner;
    }

    @Override
    @Nullable
    public String getName() {
        return this.name;
    }

    @Override
    @Nullable
    public String getDescriptor() {
        return this.descriptor;
    }

    @Override
    public int getDebugItemType() {
        return 5;
    }
}

