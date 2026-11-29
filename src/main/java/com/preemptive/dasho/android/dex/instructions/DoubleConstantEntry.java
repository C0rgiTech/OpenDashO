package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;

public class DoubleConstantEntry
extends BaseInstruction
implements RegisterShortLiteralInstruction2 {
    public DoubleConstantEntry(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
        super(param1, param2, param3);
    }

    @Override
    public int getRegisterA() {
        return this.location.getProtoIds().readByte(this.offset + 1);
    }

    @Override
    public int getLiteral() {
        return this.location.getProtoIds().readInt(this.offset + 2);
    }

    @Override
    public long getWideLiteral() {
        return this.getLiteral();
    }
}
