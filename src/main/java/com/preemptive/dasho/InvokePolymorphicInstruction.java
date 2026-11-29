package com.preemptive.dasho;

import com.preemptive.dasho.BaseInstruction;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.MethodInstruction;
import com.preemptive.dasho.NibbleUtils;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;

public class InvokePolymorphicInstruction
extends BaseInstruction
implements MethodInstruction {
    public InvokePolymorphicInstruction(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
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
    public int getVerificationError() {
        return this.location.getProtoIds().readUshort(this.offset + 2);
    }
}

