package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;
import com.preemptive.dasho.TwoWideRegisterInstruction;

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

