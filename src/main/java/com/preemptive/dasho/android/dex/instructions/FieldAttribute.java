package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.android.dex.DexReference;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;

public class FieldAttribute
extends BaseInstruction
implements TypedElement {
    public FieldAttribute(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
        super(param1, param2, param3);
    }

    @Override
    public int getRegisterA() {
        return this.location.getProtoIds().readByte(this.offset + 1);
    }

    @Override
    @NonNull
    public DexReference getReference() {
        return ReferenceFactory.create(this.location, this.opcode.opcodeValue, this.location.getProtoIds().readSmallUint(this.offset + 2));
    }

    @Override
    public int getReferenceType() {
        return this.opcode.opcodeValue;
    }
}
