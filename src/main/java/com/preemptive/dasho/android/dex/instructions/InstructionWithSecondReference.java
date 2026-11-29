package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.android.dex.DexReference;
import com.preemptive.dasho.annotations.NonNull;

public interface InstructionWithSecondReference
extends InstructionWithReference {
    @NonNull
    public DexReference getSecondReference();

    public int getSecondReferenceIndex();
}
