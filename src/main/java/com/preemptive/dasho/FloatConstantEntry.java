package com.preemptive.dasho;

import com.preemptive.dasho.BaseInstruction;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.ShortLiteralInstruction;

public class FloatConstantEntry
extends BaseInstruction
implements ShortLiteralInstruction {
    public FloatConstantEntry(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
        super(param1, param2, param3);
    }

    @Override
    public int getRegisterA() {
        return this.location.getProtoIds().readByte(this.offset + 1);
    }

    @Override
    public int getLiteral() {
        return this.location.getProtoIds().readShort(this.offset + 2);
    }

    @Override
    public long getWideLiteral() {
        return this.getLiteral();
    }
}

