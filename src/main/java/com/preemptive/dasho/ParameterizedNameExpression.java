package com.preemptive.dasho;

import com.preemptive.dasho.AbstractNamedElement2;
import com.preemptive.dasho.DexFileReader;
import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.DexMethodReference;
import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.NonNull;

public class ParameterizedNameExpression
extends AbstractNamedElement2 {
    @NonNull
    public final DexFileReader constantPool;
    private final int index;

    public ParameterizedNameExpression(@NonNull DexFileReader param1, @NonNull DexInstructionReader param2, int param3) {
        this.constantPool = param1;
        this.index = param2.readUnsignedShortAt(param3 + 1);
    }

    @Override
    @NonNull
    public DiagnosticMessage2 getMethodReference() {
        return new DexMethodReference(this.constantPool, this.index);
    }
}

