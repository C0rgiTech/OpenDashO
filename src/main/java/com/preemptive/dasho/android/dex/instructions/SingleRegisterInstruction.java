package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.support.text.Format;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;
import com.preemptive.dasho.support.validation.Preconditions2;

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
