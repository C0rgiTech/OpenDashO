package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.support.text.Format;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;
import com.preemptive.dasho.support.validation.Preconditions2;

public class LocalVariableInstruction
extends AbstractInstruction
implements TwoWideRegisterInstruction {
    public static final Format opcodeType = Format.Format32x;
    public final int firstOperand;
    public final int secondOperand;

    public LocalVariableInstruction(@NonNull Opcode param1, int param2, int param3) {
        super(param1);
        this.firstOperand = Preconditions2.checkRegisterShort(param2);
        this.secondOperand = Preconditions2.checkRegisterShort(param3);
    }

    @Override
    public int getRegisterA() {
        return this.firstOperand;
    }

    @Override
    public int getRegisterB() {
        return this.secondOperand;
    }
    public Format getFormat() {
        return opcodeType;
    }
}
