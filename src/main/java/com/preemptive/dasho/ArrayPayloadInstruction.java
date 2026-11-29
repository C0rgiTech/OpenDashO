package com.preemptive.dasho;

import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PayloadInstruction;
import java.util.List;

public interface ArrayPayloadInstruction
extends PayloadInstruction {
    public int getElementWidth();

    @NonNull
    public List<Number> getArrayElements();
}

