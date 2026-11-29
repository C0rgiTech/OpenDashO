package com.preemptive.dasho;

import com.preemptive.dasho.BaseInstruction;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexReference;
import com.preemptive.dasho.FiveRegisterDoubleReferenceInstruction;
import com.preemptive.dasho.NibbleUtils;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.ReferenceFactory;

public class DynamicInvokeInstruction
extends BaseInstruction
implements FiveRegisterDoubleReferenceInstruction {
    public DynamicInvokeInstruction(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
        super(param1, param2, param3);
    }

    @Override
    public int getRegisterCount() {
        return NibbleUtils.highNibble(this.location.getProtoIds().readByte(this.offset + 1));
    }

    @Override
    public int getSecondOperand() {
        return NibbleUtils.lowNibble(this.location.getProtoIds().readByte(this.offset + 4));
    }

    @Override
    public int getThirdOperand() {
        return NibbleUtils.highNibble(this.location.getProtoIds().readByte(this.offset + 4));
    }

    @Override
    public int getFourthOperand() {
        return NibbleUtils.lowNibble(this.location.getProtoIds().readByte(this.offset + 5));
    }

    @Override
    public int getFifthOperand() {
        return NibbleUtils.highNibble(this.location.getProtoIds().readByte(this.offset + 5));
    }

    @Override
    public int getSixthOperand() {
        return NibbleUtils.lowNibble(this.location.getProtoIds().readByte(this.offset + 1));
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

