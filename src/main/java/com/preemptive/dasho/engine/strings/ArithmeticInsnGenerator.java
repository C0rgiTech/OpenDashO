package com.preemptive.dasho.engine.strings;

import com.preemptive.dasho.bytecode.instructions.BytecodeInstruction;
import com.preemptive.dasho.bytecode.instructions.InstructionBlockList;

public final class ArithmeticInsnGenerator
extends InstructionMutationStrategy {
    private static final ArithmeticOperator[] OPERATORS = ArithmeticOperator.values();
    private int leftOperand;
    private int rightOperand;
    private ArithmeticOperator operator;
    private int value;

    @Override
    public int generateValue() {
        this.operator = OPERATORS[random.nextInt(OPERATORS.length)];
        do {
            switch (ArithmeticInsnGenerator.switchValue(this.operator)) {
                case 2: {
                    this.leftOperand = this.randomNonZeroBetween(-66, 64);
                    this.rightOperand = this.randomNonZeroBetween(-64, 64);
                    this.value = this.leftOperand - this.rightOperand;
                    break;
                }
                case 1: {
                    this.leftOperand = this.randomOneTo(127);
                    this.rightOperand = this.randomNonZeroBetween(-this.leftOperand + 1, 127);
                    this.value = this.leftOperand + this.rightOperand;
                    break;
                }
                case 3: {
                    this.leftOperand = (this.randomOneTo(31) << 1) + 1;
                    this.rightOperand = (this.randomOneTo(31) << 1) + 1;
                    this.value = this.leftOperand * this.rightOperand;
                    break;
                }
                default: {
                    break;
                }
                case 4: {
                    this.rightOperand = this.randomNonZeroBetween(31, 255);
                    this.leftOperand = this.rightOperand * this.randomNonZeroBetween(3, 7) + random.nextInt(this.rightOperand);
                    this.value = this.leftOperand / this.rightOperand;
                }
            }
        } while ((this.value & 0x7F) == 0);
        return this.value;
    }

    @Override
    public int writeInstructions(InstructionBlockList param1, int param2) {
        param2 = this.readOperand(param1, param2, this.leftOperand);
        if (this.leftOperand == this.rightOperand) {
            param1.setEntry(param2++, BytecodeInstruction.create(89));
        } else {
            param2 = this.readOperand(param1, param2, this.rightOperand);
        }
        switch (ArithmeticInsnGenerator.switchValue(this.operator)) {
            case 2: {
                param1.setEntry(param2++, BytecodeInstruction.create(100));
                return param2;
            }
            case 4: {
                param1.setEntry(param2++, BytecodeInstruction.create(108));
                return param2;
            }
            case 3: {
                param2 = this.maybeInsertNop(param1, param2, 8);
                param1.setEntry(param2++, BytecodeInstruction.create(104));
                return param2;
            }
            case 1: {
                param2 = this.maybeInsertNop(param1, param2, 8);
                param1.setEntry(param2++, BytecodeInstruction.create(96));
                return param2;
            }
            default: {
                return param2;
            }
        }
    }

    // NOTE(deobf): official switches on the synthetic switch map a/zgw$1.m, whose values are
    // ADD=1, SUB=2, MUL=3, DIV=4 (they are NOT the enum ordinals). Switching on ordinal() makes
    // ADD fall into the default branch, which leaves `value` at 0 and spins forever in
    // `while ((value & 0x7F) == 0)`.
    private static int switchValue(ArithmeticOperator param0) {
        switch (param0) {
            case ADD: {
                return 1;
            }
            case SUB: {
                return 2;
            }
            case MUL: {
                return 3;
            }
            case DIV: {
                return 4;
            }
            default: {
                return 0;
            }
        }
    }

    private static enum ArithmeticOperator {
        ADD,
        SUB,
        MUL,
        DIV;

    }
}
