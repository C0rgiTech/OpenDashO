package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;

public class LongConstantEntry
extends BaseInstruction
implements RegisterHigh16LiteralInstruction {
    public LongConstantEntry(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
        super(param1, param2, param3);
    }

    @Override
    public int getRegisterA() {
        return this.location.getProtoIds().readByte(this.offset + 1);
    }

    @Override
    public long getWideLiteral() {
        return (long)this.getNarrowLiteral() << 48;
    }

    @Override
    public short getNarrowLiteral() {
        return (short)this.location.getProtoIds().readShort(this.offset + 2);
    }
}
