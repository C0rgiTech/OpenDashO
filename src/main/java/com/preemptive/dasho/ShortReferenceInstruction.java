package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.DexReference;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;
import com.preemptive.dasho.RegisterReferenceInstruction;

public class ShortReferenceInstruction
extends AbstractInstruction
implements RegisterReferenceInstruction {
    public static final Format OPCODE = Format.Format21c;
    public final int register;
    @NonNull
    public final DexReference reference;

    public ShortReferenceInstruction(@NonNull Opcode param1, int param2, @NonNull DexReference param3) {
        super(param1);
        this.register = Preconditions2.checkRegisterByte(param2);
        this.reference = param3;
    }

    @Override
    public int getRegisterA() {
        return this.register;
    }

    @Override
    @NonNull
    public DexReference getReference() {
        return this.reference;
    }

    @Override
    public int getReferenceType() {
        return this.owner.opcodeValue;
    }
    public Format getFormat() {
        return OPCODE;
    }
}

