package com.preemptive.dasho;

import com.preemptive.dasho.AbstractInstruction;
import com.preemptive.dasho.DexReference;
import com.preemptive.dasho.Format;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;
import com.preemptive.dasho.TwoRegisterReferenceInstruction;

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

