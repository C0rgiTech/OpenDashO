package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.support.text.Format;
import com.preemptive.dasho.android.dex.LabelInstruction;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;
import com.preemptive.dasho.support.validation.Preconditions2;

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
