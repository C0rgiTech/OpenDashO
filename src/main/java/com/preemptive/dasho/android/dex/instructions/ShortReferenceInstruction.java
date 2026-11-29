package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexReference;
import com.preemptive.dasho.support.text.Format;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;
import com.preemptive.dasho.support.validation.Preconditions2;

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
