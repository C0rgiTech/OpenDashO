package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.NoOperandInstruction;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;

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

