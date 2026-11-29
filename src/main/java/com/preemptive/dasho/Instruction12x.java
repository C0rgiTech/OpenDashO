package com.preemptive.dasho;

import com.preemptive.dasho.BaseInstruction;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.NibbleUtils;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.TwoNibbleRegisterInstruction;

public class Instruction12x
extends BaseInstruction
implements TwoNibbleRegisterInstruction {
    public Instruction12x(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
        super(param1, param2, param3);
    }

    @Override
    public int getRegisterA() {
        return NibbleUtils.lowNibble(this.location.getProtoIds().readSByte(this.offset + 1));
    }

    @Override
    public int getRegisterB() {
        return NibbleUtils.highNibble(this.location.getProtoIds().readSByte(this.offset + 1));
    }
}

