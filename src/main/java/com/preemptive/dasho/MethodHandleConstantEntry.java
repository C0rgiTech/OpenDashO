package com.preemptive.dasho;

import com.preemptive.dasho.BaseInstruction;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.ThreeRegisterInstruction2;

public class MethodHandleConstantEntry
extends BaseInstruction
implements ThreeRegisterInstruction2 {
    public MethodHandleConstantEntry(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
        super(param1, param2, param3);
    }

    @Override
    public int getRegisterA() {
        return this.location.getProtoIds().readByte(this.offset + 1);
    }

    @Override
    public int getRegisterB() {
        return this.location.getProtoIds().readByte(this.offset + 2);
    }

    @Override
    public int getRegisterC() {
        return this.location.getProtoIds().readByte(this.offset + 3);
    }
}

