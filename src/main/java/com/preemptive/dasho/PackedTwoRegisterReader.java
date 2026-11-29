package com.preemptive.dasho;

import com.preemptive.dasho.BaseInstruction;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.NamedElement;
import com.preemptive.dasho.NibbleUtils;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;

public class PackedTwoRegisterReader
extends BaseInstruction
implements NamedElement {
    public PackedTwoRegisterReader(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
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

    @Override
    public int getLiteral() {
        return this.location.getProtoIds().readShort(this.offset + 2);
    }

    @Override
    public long getWideLiteral() {
        return this.getLiteral();
    }
}

