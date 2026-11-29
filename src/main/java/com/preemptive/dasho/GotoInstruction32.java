package com.preemptive.dasho;

import com.preemptive.dasho.Format;
import com.preemptive.dasho.LabelInstruction;
import com.preemptive.dasho.LocalVariableSpan;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.ShortBranchInstruction;

public class GotoInstruction32
extends LocalVariableSpan
implements ShortBranchInstruction {
    public static final Format FORMAT = Format.Format30t;

    public GotoInstruction32(@NonNull Opcode param1, @NonNull LabelInstruction param2) {
        super(param1, param2);
    }

    @Override
    public Format getFormat() {
        return FORMAT;
    }
}

