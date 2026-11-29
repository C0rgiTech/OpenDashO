package com.preemptive.dasho;

import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PayloadInstruction;
import com.preemptive.dasho.SectionSpan;
import java.util.List;

public interface DexSection
extends PayloadInstruction {
    @NonNull
    public List<? extends SectionSpan> getItems();
}

