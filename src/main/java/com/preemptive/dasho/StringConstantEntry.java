package com.preemptive.dasho;

import com.preemptive.dasho.BaseInstruction;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.RegisterRangeInstruction2;

public class StringConstantEntry
extends BaseInstruction
implements RegisterRangeInstruction2 {
    public StringConstantEntry(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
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
    public int getVerificationError() {
        return this.location.getProtoIds().readUshort(this.offset + 2);
    }
}

