package com.preemptive.dasho;

import com.preemptive.dasho.DebugItemReader;
import com.preemptive.dasho.InstructionDebugItem;
import com.preemptive.dasho.NonNull;
import javax.annotation.Nullable;

public class MethodHandleEntry
extends DebugItemReader
implements InstructionDebugItem {
    public final int tag;
    @Nullable
    public final String owner;
    @Nullable
    public final String name;
    @Nullable
    public final String descriptor;

    public MethodHandleEntry(int param1, int param2, @Nullable String param3, @Nullable String param4, @Nullable String param5) {
        super(param1);
        this.tag = param2;
        this.owner = param3;
        this.name = param4;
        this.descriptor = param5;
    }

    @NonNull
    public static MethodHandleEntry createFrom(@NonNull InstructionDebugItem param0) {
        if (param0 instanceof MethodHandleEntry) {
            return (MethodHandleEntry)param0;
        }
        return new MethodHandleEntry(param0.getCodeAddress(), param0.getInstructionOffset(), param0.getName(), param0.getOwner(), param0.getDescriptor());
    }

    @Override
    public int getInstructionOffset() {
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
        return 6;
    }
}

