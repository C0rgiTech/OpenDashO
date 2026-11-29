package com.preemptive.dasho.bytecode.instructions;

import com.preemptive.dasho.bytecode.attributes.MethodDebugInfo;
import com.preemptive.dasho.bytecode.attributes.ExceptionTableEntry;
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

    public final List<ExceptionTableEntry> getProtectedRanges() {
        return this.collectProtectedRanges(new ArrayList<ExceptionTableEntry>());
    }

    public abstract List<InstructionBlockList> collectBlocks(List<InstructionBlockList> var1);

    public abstract List<ExceptionTableEntry> collectProtectedRanges(List<ExceptionTableEntry> var1);

    public abstract BytecodeInstruction getFirstInstruction();

    public abstract BytecodeInstruction getLastInstruction();

    public abstract void invalidateTargets();

    public abstract int assignOffsets(int var1);

    public abstract void addProtectedRange(MethodDebugInfo var1);

    public abstract void resetBlocks(List<InstructionBlockList> var1);

    public abstract boolean containsStack(MethodNodeList var1);
}
