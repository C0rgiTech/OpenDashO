package com.preemptive.dasho;

import com.preemptive.dasho.Format;
import com.preemptive.dasho.IntBranchInstruction;
import com.preemptive.dasho.LabelInstruction;
import com.preemptive.dasho.LocalVariableSpan;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;

public class GotoInstruction16
extends LocalVariableSpan
implements IntBranchInstruction {
    public static final Format FORMAT = Format.Format20t;

    public GotoInstruction16(@NonNull Opcode param1, @NonNull LabelInstruction param2) {
        super(param1, param2);
    }

    @Override
    public Format getFormat() {
        return FORMAT;
    }
}

