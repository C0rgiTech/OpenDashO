package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;
import com.preemptive.dasho.TwoNibbleRegisterInstruction;

public class DimensionedInstruction
extends AbstractInstruction
implements TwoNibbleRegisterInstruction {
    public static final Format opcodeType = Format.Format12x;
    public final int firstOperand;
    public final int secondOperand;

    public DimensionedInstruction(@NonNull Opcode param1, int param2, int param3) {
        super(param1);
        this.firstOperand = Preconditions2.checkRegisterNibble(param2);
        this.secondOperand = Preconditions2.checkRegisterNibble(param3);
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

