package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.support.text.Format;
import com.preemptive.dasho.android.dex.LabelInstruction;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.Opcode;
import com.preemptive.dasho.support.validation.Preconditions2;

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
