package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;
import com.preemptive.dasho.RegisterRangeInstruction2;

public class RegisterCountLiteralInstruction
extends AbstractInstruction
implements RegisterRangeInstruction2 {
    public static final Format OPCODE = Format.Format3rmi;
    public final int registerCount;
    public final int startRegister;
    public final int literal;

    public RegisterCountLiteralInstruction(@NonNull Opcode param1, int param2, int param3, int param4) {
        super(param1);
        this.registerCount = Preconditions2.checkRegisterShort(param2);
        this.startRegister = Preconditions2.checkRegisterCount(param3);
        this.literal = param4;
    }

    @Override
    public int getRegisterCount2() {
        return this.registerCount;
    }

    @Override
    public int getRegisterCount() {
        return this.startRegister;
    }

    @Override
    public int getVerificationError() {
        return this.literal;
    }

    
    public Format getFormat() {
        return OPCODE;
    }
}

