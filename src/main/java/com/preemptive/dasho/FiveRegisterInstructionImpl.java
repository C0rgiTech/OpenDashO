package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.DexReference;
import com.preemptive.dasho.FiveRegisterInstruction;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;

public class FiveRegisterInstructionImpl
extends AbstractInstruction
implements FiveRegisterInstruction {
    public static final Format FORMAT = Format.Format35c;
    public final int registerCount;
    public final int registerB;
    public final int registerC;
    public final int registerD;
    public final int registerE;
    public final int registerF;
    @NonNull
    public final DexReference reference;

    public FiveRegisterInstructionImpl(@NonNull Opcode param1, int param2, int param3, int param4, int param5, int param6, int param7, @NonNull DexReference param8) {
        super(param1);
        this.registerCount = Preconditions2.checkRegisterRange(param2);
        this.registerB = param2 > 0 ? Preconditions2.checkRegisterNibble(param3) : 0;
        this.registerC = param2 > 1 ? Preconditions2.checkRegisterNibble(param4) : 0;
        this.registerD = param2 > 2 ? Preconditions2.checkRegisterNibble(param5) : 0;
        this.registerE = param2 > 3 ? Preconditions2.checkRegisterNibble(param6) : 0;
        this.registerF = param2 > 4 ? Preconditions2.checkRegisterNibble(param7) : 0;
        this.reference = param8;
    }

    @Override
    public int getRegisterCount() {
        return this.registerCount;
    }

    @Override
    public int getSecondOperand() {
        return this.registerB;
    }

    @Override
    public int getThirdOperand() {
        return this.registerC;
    }

    @Override
    public int getFourthOperand() {
        return this.registerD;
    }

    @Override
    public int getFifthOperand() {
        return this.registerE;
    }

    @Override
    public int getSixthOperand() {
        return this.registerF;
    }

    @Override
    @NonNull
    public DexReference getReference() {
        return this.reference;
    }

    @Override
    public int getReferenceType() {
        return this.owner.opcodeValue;
    }

    public Format getFormat() {
        return FORMAT;
    }
}

