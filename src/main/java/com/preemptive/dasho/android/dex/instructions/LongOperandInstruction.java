package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.support.text.Format;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;
import com.preemptive.dasho.support.validation.Preconditions2;

public class LongOperandInstruction
extends AbstractInstruction
implements BoundedElement {
    public static final Format KIND = Format.Format51l;
    public final int opcode;
    public final long operand;

    public LongOperandInstruction(@NonNull Opcode param1, int param2, long param3) {
        super(param1);
        this.opcode = Preconditions2.checkRegisterByte(param2);
        this.operand = param3;
    }

    @Override
    public int getRegisterA() {
        return this.opcode;
    }

    @Override
    public long getWideLiteral() {
        return this.operand;
    }

    public Format getFormat() {
        return KIND;
    }
}
