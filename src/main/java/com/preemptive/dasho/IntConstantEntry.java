package com.preemptive.dasho;

import com.preemptive.dasho.BaseInstruction;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.NibbleLiteralInstruction;
import com.preemptive.dasho.NibbleUtils;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;

public class IntConstantEntry
extends BaseInstruction
implements NibbleLiteralInstruction {
    public IntConstantEntry(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
        super(param1, param2, param3);
    }

    @Override
    public int getRegisterA() {
        return NibbleUtils.lowNibble(this.location.getProtoIds().readSByte(this.offset + 1));
    }

    @Override
    public int getLiteral() {
        return NibbleUtils.highNibbleSigned(this.location.getProtoIds().readSByte(this.offset + 1));
    }

    @Override
    public long getWideLiteral() {
        return this.getLiteral();
    }
}

