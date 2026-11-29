package com.preemptive.dasho;

import com.preemptive.dasho.InstructionBlockList;
import com.preemptive.dasho.InstructionMutationStrategy;

public final class RandomOpcodeGenerator
extends InstructionMutationStrategy {
    private int opcode;

    @Override
    public int generateValue() {
        this.opcode = this.randomOneTo(126);
        return this.opcode;
    }

    @Override
    public int writeInstructions(InstructionBlockList param1, int param2) {
        return this.readOperand(param1, param2, this.opcode);
    }
}

