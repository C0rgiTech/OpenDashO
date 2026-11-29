package com.preemptive.dasho;

import com.preemptive.dasho.InstructionBlockList;

public class BlockReference {
    private InstructionBlockList block;

    public BlockReference(InstructionBlockList param1) {
        this.block = param1;
    }

    public InstructionBlockList getBlock() {
        return this.block;
    }

    public void setBlock(InstructionBlockList param1) {
        this.block = param1;
    }
}

