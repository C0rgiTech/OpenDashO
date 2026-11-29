package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.support.text.Format;
import com.preemptive.dasho.android.dex.LabelInstruction;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;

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
