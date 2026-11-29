package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;
import com.preemptive.dasho.RegisterIndexInstruction;

public class IndexedInstruction
extends AbstractInstruction
implements RegisterIndexInstruction {
    public static final Format opcodeType = Format.Format22x;
    public final int firstOperand;
    public final int secondOperand;

    public IndexedInstruction(@NonNull Opcode param1, int param2, int param3) {
        super(param1);
        this.firstOperand = Preconditions2.checkRegisterByte(param2);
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

