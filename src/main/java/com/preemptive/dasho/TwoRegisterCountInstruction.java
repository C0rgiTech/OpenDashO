package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;
import com.preemptive.dasho.TwoRegisterOffsetInstruction;

public class TwoRegisterCountInstruction
extends AbstractInstruction
implements TwoRegisterOffsetInstruction {
    public static final Format OPCODE = Format.Format22cs;
    public final int registerA;
    public final int registerB;
    public final int registerCount;

    public TwoRegisterCountInstruction(@NonNull Opcode param1, int param2, int param3, int param4) {
        super(param1);
        this.registerA = Preconditions2.checkRegisterNibble(param2);
        this.registerB = Preconditions2.checkRegisterNibble(param3);
        this.registerCount = param4;
    }

    @Override
    public int getRegisterA() {
        return this.registerA;
    }

    @Override
    public int getRegisterB() {
        return this.registerB;
    }

    @Override
    public int getRegisterCount() {
        return this.registerCount;
    }

    public Format getFormat() {
        return OPCODE;
    }
}

