package com.preemptive.dasho;

import com.preemptive.dasho.Format;
import com.preemptive.dasho.LabelInstruction;
import com.preemptive.dasho.LocalVariableSpan;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;
import com.preemptive.dasho.SingleRegisterInstruction2;

public class ReferenceInstruction
extends LocalVariableSpan
implements SingleRegisterInstruction2 {
    public static final Format OPCODE = Format.Format31t;
    public final int registerA;

    public ReferenceInstruction(@NonNull Opcode param1, int param2, @NonNull LabelInstruction param3) {
        super(param1, param3);
        this.registerA = Preconditions2.checkRegisterByte(param2);
    }

    @Override
    public int getRegisterA() {
        return this.registerA;
    }

    @Override
    public Format getFormat() {
        return OPCODE;
    }
}

