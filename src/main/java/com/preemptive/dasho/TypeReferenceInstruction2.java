package com.preemptive.dasho;

import com.preemptive.dasho.Format;
import com.preemptive.dasho.LabelInstruction;
import com.preemptive.dasho.LocalVariableSpan;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.Opcode;
import com.preemptive.dasho.Preconditions2;
import com.preemptive.dasho.SwitchEntryItem;

public class TypeReferenceInstruction2
extends LocalVariableSpan
implements SwitchEntryItem {
    public static final Format OPCODE = Format.Format21t;
    public final int registerA;

    public TypeReferenceInstruction2(@NonNull Opcode param1, int param2, @NonNull LabelInstruction param3) {
        super(param1, param3);
        this.registerA = Preconditions2.checkRegisterByte(param2);
    }

    @Override
    public int getRegisterA() {
        return this.registerA;
    }

    public Format getFormat() {
        return OPCODE;
    }
}

