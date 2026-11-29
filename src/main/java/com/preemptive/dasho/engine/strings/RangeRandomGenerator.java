package com.preemptive.dasho.engine.strings;

import com.preemptive.dasho.bytecode.instructions.BytecodeInstruction;
import com.preemptive.dasho.bytecode.instructions.InstructionBlockList;

public final class RangeRandomGenerator
extends InstructionMutationStrategy {
    private int lowBound;
    private int highBound;
    private int rangeWidth;
    private int upperOffset;
    private int lastValue;

    @Override
    public int generateValue() {
        do {
            this.highBound = this.randomNonZeroBetween(2, 5);
            this.lowBound = this.highBound * this.randomOneTo(5) + random.nextInt(this.highBound);
            this.rangeWidth = this.randomNonZeroBetween(2, 5);
            this.upperOffset = this.rangeWidth * this.randomOneTo(5) + random.nextInt(this.rangeWidth);
            this.lastValue = (this.lowBound * this.upperOffset + this.highBound * this.rangeWidth) / (this.highBound * this.upperOffset);
        } while ((this.lastValue & 0x7F) == 0 || this.lowBound == this.highBound || this.rangeWidth == this.upperOffset || this.highBound == 1 || this.upperOffset == 1);
        return this.lastValue;
    }

    @Override
    public int writeInstructions(InstructionBlockList param1, int param2) {
        param2 = this.nextBoundedInt(param1, param2, this.lowBound, this.upperOffset);
        param2 = this.nextBoundedInt(param1, param2, this.highBound, this.rangeWidth);
        param1.setEntry(param2++, BytecodeInstruction.create(96));
        param2 = this.nextBoundedInt(param1, param2, this.highBound, this.upperOffset);
        param1.setEntry(param2++, BytecodeInstruction.create(108));
        return param2;
    }

    private final int nextBoundedInt(InstructionBlockList param1, int param2, int param3, int param4) {
        if (param3 < param4) {
            int v5 = param3;
            param3 = param4;
            param4 = v5;
        }
        param2 = this.readOperand(param1, param2, param3);
        switch (param4) {
            case 8: {
                param2 = this.readOperand(param1, param2, 3);
                param1.setEntry(param2++, BytecodeInstruction.create(120));
                return param2;
            }
            case 4: {
                param2 = this.readOperand(param1, param2, 2);
                param1.setEntry(param2++, BytecodeInstruction.create(120));
                return param2;
            }
            case 3: {
                param1.setEntry(param2++, BytecodeInstruction.create(89));
                param1.setEntry(param2++, BytecodeInstruction.create(90));
                param1.setEntry(param2++, BytecodeInstruction.create(96));
                param1.setEntry(param2++, BytecodeInstruction.create(96));
                return param2;
            }
            case 7: {
                param1.setEntry(param2++, BytecodeInstruction.create(89));
                param1.setEntry(param2++, BytecodeInstruction.create(90));
                param1.setEntry(param2++, BytecodeInstruction.create(96));
                param1.setEntry(param2++, BytecodeInstruction.create(89));
                param1.setEntry(param2++, BytecodeInstruction.create(90));
                param1.setEntry(param2++, BytecodeInstruction.create(96));
                param1.setEntry(param2++, BytecodeInstruction.create(96));
                param1.setEntry(param2++, BytecodeInstruction.create(96));
                return param2;
            }
            case 16: {
                param2 = this.readOperand(param1, param2, 4);
                param1.setEntry(param2++, BytecodeInstruction.create(120));
                return param2;
            }
            case 6: {
                param1.setEntry(param2++, BytecodeInstruction.create(89));
                param1.setEntry(param2++, BytecodeInstruction.create(90));
                param1.setEntry(param2++, BytecodeInstruction.create(96));
                param1.setEntry(param2++, BytecodeInstruction.create(90));
                param1.setEntry(param2++, BytecodeInstruction.create(87));
                param2 = this.readOperand(param1, param2, 2);
                param1.setEntry(param2++, BytecodeInstruction.create(120));
                param1.setEntry(param2++, BytecodeInstruction.create(96));
                return param2;
            }
            case 5: {
                param1.setEntry(param2++, BytecodeInstruction.create(89));
                param2 = this.readOperand(param1, param2, 2);
                param1.setEntry(param2++, BytecodeInstruction.create(120));
                param1.setEntry(param2++, BytecodeInstruction.create(96));
                return param2;
            }
            default: {
                if (param3 == param4) {
                    param1.setEntry(param2++, BytecodeInstruction.create(89));
                } else {
                    param2 = this.readOperand(param1, param2, param4);
                }
                param1.setEntry(param2++, BytecodeInstruction.create(104));
                return param2;
            }
            case 2:
        }
        param1.setEntry(param2++, BytecodeInstruction.create(89));
        param1.setEntry(param2++, BytecodeInstruction.create(96));
        return param2;
    }
}
