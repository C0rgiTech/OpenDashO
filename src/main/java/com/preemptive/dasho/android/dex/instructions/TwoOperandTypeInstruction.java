package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexReference;
import com.preemptive.dasho.support.text.Format;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;
import com.preemptive.dasho.support.validation.Preconditions2;

public class TwoOperandTypeInstruction
extends AbstractInstruction
implements ReferenceOffsetInstruction {
    public static final Format OPCODE = Format.Format3rc;
    public final int firstIntOperand;
    public final int secondIntOperand;
    @NonNull
    public final DexReference typeRef;

    public TwoOperandTypeInstruction(@NonNull Opcode param1, int param2, int param3, @NonNull DexReference param4) {
        super(param1);
        this.firstIntOperand = Preconditions2.checkRegisterShort(param2);
        this.secondIntOperand = Preconditions2.checkRegisterCount(param3);
        this.typeRef = param4;
    }

    @Override
    public int getRegisterCount2() {
        return this.firstIntOperand;
    }

    @Override
    public int getRegisterCount() {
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
