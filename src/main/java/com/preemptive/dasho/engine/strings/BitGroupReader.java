package com.preemptive.dasho.engine.strings;

import com.preemptive.dasho.bytecode.instructions.BytecodeInstruction;
import com.preemptive.dasho.bytecode.instructions.InstructionBlockList;

public final class BitGroupReader
extends InstructionMutationStrategy {
    private int highBits;
    private int lowBits;
    private int value;

    @Override
    public int generateValue() {
        do {
            this.highBits = this.randomNonZeroBetween(3, 63);
            this.lowBits = this.randomNonZeroBetween(5, 127);
            this.value = this.highBits + this.lowBits << 1;
        } while ((this.value & 0x7F) == 0);
        return this.value;
    }

    @Override
    public int writeInstructions(InstructionBlockList param1, int param2) {
        param2 = this.readOperand(param1, param2, this.highBits);
        if (this.highBits == this.lowBits) {
            param1.setEntry(param2++, BytecodeInstruction.create(89));
        } else {
            param2 = this.readOperand(param1, param2, this.lowBits);
        }
        if (random.nextBoolean()) {
            param1.setEntry(param2++, BytecodeInstruction.create(92));
        } else {
            param1.setEntry(param2++, BytecodeInstruction.create(90));
            param2 = this.readOperand(param1, param2, this.highBits);
        }
        int v3 = 0;
        while (v3 < 3) {
            param2 = this.maybeInsertNop(param1, param2, 4);
            param1.setEntry(param2++, BytecodeInstruction.create(96));
            ++v3;
        }
        return param2;
    }
}
