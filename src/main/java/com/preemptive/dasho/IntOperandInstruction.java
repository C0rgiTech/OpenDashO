package com.preemptive.dasho;

import com.preemptive.dasho.Format;
import com.preemptive.dasho.LabelInstruction;
import com.preemptive.dasho.LocalVariableSpan;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;
import com.preemptive.dasho.TwoRegisterBranchInstruction;

public class IntOperandInstruction
extends LocalVariableSpan
implements TwoRegisterBranchInstruction {
    public static final Format opcodeType = Format.Format22t;
    public final int firstOperand;
    public final int secondOperand;

    public IntOperandInstruction(@NonNull Opcode param1, int param2, int param3, @NonNull LabelInstruction param4) {
        super(param1, param4);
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

