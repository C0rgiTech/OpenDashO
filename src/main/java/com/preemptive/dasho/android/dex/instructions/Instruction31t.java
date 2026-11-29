package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;

public class Instruction31t
extends BaseInstruction
implements SingleRegisterInstruction2 {
    public Instruction31t(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
        super(param1, param2, param3);
    }

    @Override
    public int getRegisterA() {
        return this.location.getProtoIds().readByte(this.offset + 1);
    }

    @Override
    public int getOperandIndex() {
        return this.location.getProtoIds().readInt(this.offset + 2);
    }
}
