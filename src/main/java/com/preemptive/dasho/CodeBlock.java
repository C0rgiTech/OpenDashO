package com.preemptive.dasho;

import com.preemptive.dasho.BytecodeInstruction;
import com.preemptive.dasho.InstructionBlockList;
import com.preemptive.dasho.MethodDebugInfo;
import com.preemptive.dasho.MethodIdItem;
import com.preemptive.dasho.MethodNodeList;
import java.util.ArrayList;
import java.util.List;

public abstract class CodeBlock {
    public final MethodNodeList owner;

    public CodeBlock(MethodNodeList param1) {
        this.owner = param1;
    }

    public final MethodNodeList getOwner() {
        return this.owner;
    }

    public final List<InstructionBlockList> getBlocks() {
        return this.collectBlocks(new ArrayList<InstructionBlockList>());
    }

    public final List<MethodIdItem> getProtectedRanges() {
        return this.collectProtectedRanges(new ArrayList<MethodIdItem>());
    }

    public abstract List<InstructionBlockList> collectBlocks(List<InstructionBlockList> var1);

    public abstract List<MethodIdItem> collectProtectedRanges(List<MethodIdItem> var1);

    public abstract BytecodeInstruction getFirstInstruction();

    public abstract BytecodeInstruction getLastInstruction();

    public abstract void invalidateTargets();

    public abstract int assignOffsets(int var1);

    public abstract void addProtectedRange(MethodDebugInfo var1);

    public abstract void resetBlocks(List<InstructionBlockList> var1);

    public abstract boolean containsStack(MethodNodeList var1);
}

