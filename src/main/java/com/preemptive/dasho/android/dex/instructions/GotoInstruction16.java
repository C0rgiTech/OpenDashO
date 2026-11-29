package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.support.text.Format;
import com.preemptive.dasho.android.dex.LabelInstruction;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;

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
