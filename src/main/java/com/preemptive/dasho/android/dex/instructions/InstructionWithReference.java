package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexReference;
import com.preemptive.dasho.annotations.NonNull;

public interface InstructionWithReference
extends Instruction {
    @NonNull
    public DexReference getReference();

    public int getReferenceType();
}
