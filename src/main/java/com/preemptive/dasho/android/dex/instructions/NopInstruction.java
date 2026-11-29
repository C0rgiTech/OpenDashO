package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.support.text.Format;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;

public class NopInstruction
extends AbstractInstruction
implements NoOperandInstruction {
    public static final Format INSTRUCTION_KIND = Format.Format10x;

    public NopInstruction(@NonNull Opcode param1) {
        super(param1);
    }

    public Format getFormat() {
        return INSTRUCTION_KIND;
    }
}
