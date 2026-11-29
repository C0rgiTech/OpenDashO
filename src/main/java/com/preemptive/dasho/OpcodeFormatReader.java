package com.preemptive.dasho;

import com.preemptive.dasho.BaseInstruction;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.NoOperandInstruction;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;

public class OpcodeFormatReader
extends BaseInstruction
implements NoOperandInstruction {
    public OpcodeFormatReader(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
        super(param1, param2, param3);
    }
}

