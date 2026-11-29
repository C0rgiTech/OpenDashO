package com.preemptive.dasho;

import com.preemptive.dasho.DexReference;
import com.preemptive.dasho.Instruction;
import com.preemptive.dasho.NonNull;

public interface InstructionWithReference
extends Instruction {
    @NonNull
    public DexReference getReference();

    public int getReferenceType();
}

