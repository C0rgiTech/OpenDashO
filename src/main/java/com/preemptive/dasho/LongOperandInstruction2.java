package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;
import com.preemptive.dasho.RegisterHigh16LiteralInstruction;

public class LongOperandInstruction2
extends AbstractInstruction
implements RegisterHigh16LiteralInstruction {
    public static final Format OPCODE = Format.Format21lh;
    public final int intOperand;
    public final long longOperand;

    public LongOperandInstruction2(@NonNull Opcode param1, int param2, long param3) {
        super(param1);
        this.intOperand = Preconditions2.checkRegisterByte(param2);
        this.longOperand = Preconditions2.checkLiteralLong(param3);
    }

    @Override
    public int getRegisterA() {
        return this.intOperand;
    }

    @Override
    public long getWideLiteral() {
        return this.longOperand;
    }

    @Override
    public short getNarrowLiteral() {
        return (short)(this.longOperand >>> 48);
    }

    public Format getFormat() {
        return OPCODE;
    }
}

