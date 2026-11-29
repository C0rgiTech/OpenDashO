package com.preemptive.dasho;

import com.preemptive.dasho.BaseInstruction;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.ReservedInstruction;

public class UnresolvedInstruction
extends BaseInstruction
implements ReservedInstruction {
    public UnresolvedInstruction(@NonNull DexFileReader param1, int param2) {
        super(param1, Opcode.NOP, param2);
    }
}

