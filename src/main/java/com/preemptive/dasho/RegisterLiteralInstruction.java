package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;
import com.preemptive.dasho.RegisterShortLiteralInstruction;

public class RegisterLiteralInstruction
extends AbstractInstruction
implements RegisterShortLiteralInstruction {
    public static final Format OPCODE = Format.Format21ih;
    public final int registerA;
    public final int literal;

    public RegisterLiteralInstruction(@NonNull Opcode param1, int param2, int param3) {
        super(param1);
        this.registerA = Preconditions2.checkRegisterByte(param2);
        this.literal = Preconditions2.checkLiteralInt(param3);
    }

    @Override
    public int getRegisterA() {
        return this.registerA;
    }

    @Override
    public int getLiteral() {
        return this.literal;
    }

    @Override
    public long getWideLiteral() {
        return this.literal;
    }

    @Override
    public short getNarrowLiteral() {
        return (short)(this.literal >>> 16);
    }

    @Override
    public Format getFormat() {
        return OPCODE;
    }
}

