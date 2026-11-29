package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.IndexedElement;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;

public class SevenIntInstruction
extends AbstractInstruction
implements IndexedElement {
    public static final Format OPCODE = Format.Format35ms;
    public final int firstOperand;
    public final int secondOperand;
    public final int thirdOperand;
    public final int fourthOperand;
    public final int fifthOperand;
    public final int sixthOperand;
    public final int seventhOperand;

    public SevenIntInstruction(@NonNull Opcode param1, int param2, int param3, int param4, int param5, int param6, int param7, int param8) {
        super(param1);
        this.firstOperand = Preconditions2.checkRegisterRange(param2);
        this.secondOperand = param2 > 0 ? Preconditions2.checkRegisterNibble(param3) : 0;
        this.thirdOperand = param2 > 1 ? Preconditions2.checkRegisterNibble(param4) : 0;
        this.fourthOperand = param2 > 2 ? Preconditions2.checkRegisterNibble(param5) : 0;
        this.fifthOperand = param2 > 3 ? Preconditions2.checkRegisterNibble(param6) : 0;
        this.sixthOperand = param2 > 4 ? Preconditions2.checkRegisterNibble(param7) : 0;
        this.seventhOperand = param8;
    }

    @Override
    public int getRegisterCount() {
        return this.firstOperand;
    }

    @Override
    public int getSecondOperand() {
        return this.secondOperand;
    }

    @Override
    public int getThirdOperand() {
        return this.thirdOperand;
    }

    @Override
    public int getFourthOperand() {
        return this.fourthOperand;
    }

    @Override
    public int getFifthOperand() {
        return this.fifthOperand;
    }

    @Override
    public int getSixthOperand() {
        return this.sixthOperand;
    }

    @Override
    public int getCodeOffset() {
        return this.seventhOperand;
    }

    public Format getFormat() {
        return OPCODE;
    }
    public Opcode getOpcode() {
        return this.owner;
    }
}
