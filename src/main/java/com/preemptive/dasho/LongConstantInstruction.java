package com.preemptive.dasho;

import com.preemptive.dasho.BaseInstruction;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.OneRegisterInstruction2;
import com.preemptive.dasho.Opcode;

public class LongConstantInstruction
extends BaseInstruction
implements OneRegisterInstruction2 {
    public LongConstantInstruction(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
        super(param1, param2, param3);
    }

    @Override
    public int getRegisterA() {
        return this.location.getProtoIds().readByte(this.offset + 1);
    }
}

