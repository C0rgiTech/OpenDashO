package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;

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
