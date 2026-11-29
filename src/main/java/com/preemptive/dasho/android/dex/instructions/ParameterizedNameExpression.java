package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.project.rules.AbstractNamedElement2;
import com.preemptive.dasho.android.dex.DexFileReader;
import com.preemptive.dasho.android.dex.DexInstructionReader;
import com.preemptive.dasho.android.dex.DexMethodReference;
import com.preemptive.dasho.android.dex.DiagnosticMessage2;
import com.preemptive.dasho.annotations.NonNull;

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
