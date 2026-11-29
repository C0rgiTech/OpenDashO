package com.preemptive.dasho.android.dex.instructions;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.android.dex.SectionSpan;
import java.util.List;

public interface ItemSection
extends DexSection {
    @Override
    @NonNull
    public List<? extends SectionSpan> getItems();
}
