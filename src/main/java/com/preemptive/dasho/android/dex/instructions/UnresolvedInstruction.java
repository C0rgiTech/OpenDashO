package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;

public class UnresolvedInstruction
extends BaseInstruction
implements ReservedInstruction {
    public UnresolvedInstruction(@NonNull DexFileReader param1, int param2) {
        super(param1, Opcode.NOP, param2);
    }
}
