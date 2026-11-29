package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.android.dex.DexReference;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;

public class TypeReferenceInstruction
extends BaseInstruction
implements TypeInstruction {
    public TypeReferenceInstruction(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
        super(param1, param2, param3);
    }

    @Override
    public int getRegisterCount() {
        return this.location.getProtoIds().readByte(this.offset + 1);
    }

    @Override
    public int getRegisterCount2() {
        return this.location.getProtoIds().readUshort(this.offset + 4);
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

    @Override
    public DexReference getSecondReference() {
        return ReferenceFactory.create(this.location, this.opcode.referenceType, this.location.getProtoIds().readUshort(this.offset + 6));
    }

    @Override
    public int getSecondReferenceIndex() {
        return this.opcode.referenceType;
    }
}
