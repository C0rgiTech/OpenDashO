package com.preemptive.dasho.engine.strings;

import com.preemptive.dasho.bytecode.instructions.InstructionBlockList;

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
