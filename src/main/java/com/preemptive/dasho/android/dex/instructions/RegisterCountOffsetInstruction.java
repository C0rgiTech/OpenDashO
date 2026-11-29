package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.support.text.Format;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;
import com.preemptive.dasho.support.validation.Preconditions2;

public class RegisterCountOffsetInstruction
extends AbstractInstruction
implements FieldInstruction {
    public static final Format OPCODE = Format.Format3rms;
    public final int registerCount;
    public final int startRegister;
    public final int codeOffset;

    public RegisterCountOffsetInstruction(@NonNull Opcode param1, int param2, int param3, int param4) {
        super(param1);
        this.registerCount = Preconditions2.checkRegisterShort(param2);
        this.startRegister = Preconditions2.checkRegisterCount(param3);
        this.codeOffset = param4;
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
    public int getCodeOffset() {
        return this.codeOffset;
    }


    public Format getFormat() {
        return OPCODE;
    }
}
