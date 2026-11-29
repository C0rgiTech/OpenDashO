package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.android.dex.DexReference;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;

public class Instruction22c
extends BaseInstruction
implements TwoRegisterReferenceInstruction {
    public Instruction22c(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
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
    @NonNull
    public DexReference getReference() {
        return ReferenceFactory.create(this.location, this.opcode.opcodeValue, this.location.getProtoIds().readUshort(this.offset + 2));
    }

    @Override
    public int getReferenceType() {
        return this.opcode.opcodeValue;
    }
}
