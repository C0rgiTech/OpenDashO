package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;
import com.preemptive.dasho.ShortLiteralInstruction;

public class IntPairInstruction
extends AbstractInstruction
implements ShortLiteralInstruction {
    public static final Format OPCODE = Format.Format21s;
    public final int firstOperand;
    public final int secondOperand;

    public IntPairInstruction(@NonNull Opcode param1, int param2, int param3) {
        super(param1);
        this.firstOperand = Preconditions2.checkRegisterByte(param2);
        this.secondOperand = Preconditions2.checkLiteralShort(param3);
    }

    @Override
    public int getRegisterA() {
        return this.firstOperand;
    }

    @Override
    public int getLiteral() {
        return this.secondOperand;
    }

    @Override
    public long getWideLiteral() {
        return this.secondOperand;
    }

    public Format getFormat() {
        return OPCODE;
    }
    public Opcode getOpcode() {
        return this.owner;
    }
}
