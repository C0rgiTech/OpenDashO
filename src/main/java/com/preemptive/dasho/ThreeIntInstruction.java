package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.NamedElement;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;

public class ThreeIntInstruction
extends AbstractInstruction
implements NamedElement {
    public static final Format OPCODE = Format.Format22s;
    public final int firstOperand;
    public final int secondOperand;
    public final int thirdOperand;

    public ThreeIntInstruction(@NonNull Opcode param1, int param2, int param3, int param4) {
        super(param1);
        this.firstOperand = Preconditions2.checkRegisterNibble(param2);
        this.secondOperand = Preconditions2.checkRegisterNibble(param3);
        this.thirdOperand = Preconditions2.checkLiteralShort(param4);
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

