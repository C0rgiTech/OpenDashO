package com.preemptive.dasho;

import com.preemptive.dasho.DexSection;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.SectionSpan;
import java.util.List;

public interface ItemSection
extends DexSection {
    @Override
    @NonNull
    public List<? extends SectionSpan> getItems();
}

