package com.preemptive.dasho.engine.strings;

import com.preemptive.dasho.bytecode.instructions.BytecodeInstruction;
import com.preemptive.dasho.bytecode.instructions.InstructionBlockList;
import java.util.Random;

public abstract class InstructionMutationStrategy {
    public static final Random random = InstructionMutationStrategy.createRandom();

    private static Random createRandom() {
        String v0 = System.getProperty("dasho.junk.seed");
        if (v0 == null) {
            return new Random();
        }
        return new Random(Long.parseLong(v0));
    }

    public int randomOneTo(int param1) {
        return random.nextInt(param1) + 1;
    }

    public int randomNonZeroBetween(int param1, int param2) {
        int v3;
        while ((v3 = random.nextInt(param2 - param1) + param1) == 0) {
        }
        return v3;
    }

    public int readOperand(InstructionBlockList param1, int param2, int param3) {
        return param1.insertAt(param2, param3);
    }

    public int maybeInsertNop(InstructionBlockList param1, int param2, int param3) {
        if (random.nextInt(param3) == 1) {
            param1.setEntry(param2++, BytecodeInstruction.create(95));
        }
        return param2;
    }

    public abstract int generateValue();

    public abstract int writeInstructions(InstructionBlockList var1, int var2);
}
