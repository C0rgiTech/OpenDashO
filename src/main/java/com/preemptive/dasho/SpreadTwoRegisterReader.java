package com.preemptive.dasho;

import com.preemptive.dasho.BaseInstruction;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.InvokeDynamicInstruction;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;

public class SpreadTwoRegisterReader
extends BaseInstruction
implements InvokeDynamicInstruction {
    public SpreadTwoRegisterReader(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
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
    public int getLiteral() {
        return this.location.getProtoIds().readSByte(this.offset + 3);
    }

    @Override
    public long getWideLiteral() {
        return this.getLiteral();
    }
}

