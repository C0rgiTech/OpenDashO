package com.preemptive.dasho;

import com.preemptive.dasho.ByteBranchInstruction;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.LabelInstruction;
import com.preemptive.dasho.LocalVariableSpan;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;

public class GotoInstruction8
extends LocalVariableSpan
implements ByteBranchInstruction {
    public static final Format FORMAT = Format.Format10t;

    public GotoInstruction8(@NonNull Opcode param1, @NonNull LabelInstruction param2) {
        super(param1, param2);
    }

    public Format getFormat() {
        return FORMAT;
    }
}

