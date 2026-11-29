package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.OneRegisterInstruction2;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;

public class SingleRegisterInstruction
extends AbstractInstruction
implements OneRegisterInstruction2 {
    public static final Format OPCODE = Format.Format11x;
    public final int registerNumber;

    public SingleRegisterInstruction(@NonNull Opcode param1, int param2) {
        super(param1);
        this.registerNumber = Preconditions2.checkRegisterByte(param2);
    }

    @Override
    public int getRegisterA() {
        return this.registerNumber;
    }

    @Override
    public Format getFormat() {
        return OPCODE;
    }
}

