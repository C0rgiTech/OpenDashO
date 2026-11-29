package com.preemptive.dasho;

import com.preemptive.dasho.BaseInstruction;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.ShortBranchInstruction;

public class StringConstantInstruction
extends BaseInstruction
implements ShortBranchInstruction {
    public StringConstantInstruction(@NonNull DexFileReader param1, @NonNull Opcode param2, int param3) {
        super(param1, param2, param3);
    }

    @Override
    public int getOperandIndex() {
        return this.location.getProtoIds().readInt(this.offset + 2);
    }
}

