package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.support.text.Format;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;
import com.preemptive.dasho.support.validation.Preconditions2;

public class ThreeIntInstructionAlt
extends AbstractInstruction
implements InvokeDynamicInstruction {
    public static final Format OPCODE = Format.Format22b;
    public final int firstOperand;
    public final int secondOperand;
    public final int thirdOperand;

    public ThreeIntInstructionAlt(@NonNull Opcode param1, int param2, int param3, int param4) {
        super(param1);
        this.firstOperand = Preconditions2.checkRegisterByte(param2);
        this.secondOperand = Preconditions2.checkRegisterByte(param3);
        this.thirdOperand = Preconditions2.checkLiteralByte(param4);
    }

    @Override
    public int getRegisterA() {
        return this.firstOperand;
    }

    @Override
    public int getRegisterB() {
        return this.secondOperand;
    }

    @Override
    public int getLiteral() {
        return this.thirdOperand;
    }

    @Override
    public long getWideLiteral() {
        return this.thirdOperand;
    }

    public Format getFormat() {
        return OPCODE;
    }
}
