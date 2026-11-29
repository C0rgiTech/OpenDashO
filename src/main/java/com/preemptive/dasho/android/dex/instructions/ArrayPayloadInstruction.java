package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.annotations.NonNull;
import java.util.List;

public interface ArrayPayloadInstruction
extends PayloadInstruction {
    public int getElementWidth();

    @NonNull
    public List<Number> getArrayElements();
}
