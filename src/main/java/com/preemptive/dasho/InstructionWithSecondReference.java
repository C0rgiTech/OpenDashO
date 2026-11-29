package com.preemptive.dasho;

import com.preemptive.dasho.DexReference;
import com.preemptive.dasho.InstructionWithReference;
import com.preemptive.dasho.NonNull;

public interface InstructionWithSecondReference
extends InstructionWithReference {
    @NonNull
    public DexReference getSecondReference();

    public int getSecondReferenceIndex();
}

