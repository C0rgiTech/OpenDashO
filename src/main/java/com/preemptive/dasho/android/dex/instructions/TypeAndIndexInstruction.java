package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexReference;
import com.preemptive.dasho.support.text.Format;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;
import com.preemptive.dasho.support.validation.Preconditions2;

public class TypeAndIndexInstruction
extends AbstractInstruction
implements TwoRegisterReferenceInstruction {
    public static final Format OPCODE = Format.Format22c;
    public final int firstIntOperand;
    public final int secondIntOperand;
    @NonNull
    public final DexReference typeRef;

    public TypeAndIndexInstruction(@NonNull Opcode param1, int param2, int param3, @NonNull DexReference param4) {
        super(param1);
        this.firstIntOperand = Preconditions2.checkRegisterNibble(param2);
        this.secondIntOperand = Preconditions2.checkRegisterNibble(param3);
        this.typeRef = param4;
    }

    @Override
    public int getRegisterA() {
        return this.firstIntOperand;
    }

    @Override
    public int getRegisterB() {
        return this.secondIntOperand;
    }

    @Override
    @NonNull
    public DexReference getReference() {
        return this.typeRef;
    }

    @Override
    public int getReferenceType() {
        return this.owner.opcodeValue;
    }


    public Format getFormat() {
        return OPCODE;
    }
}
