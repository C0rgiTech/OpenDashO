package com.preemptive.dasho;

import com.preemptive.dasho.IndexSection;
import javax.annotation.Nullable;

public interface KeyOffsetLookup<Key>
extends IndexSection<Key> {
    public int getItemOffset(@Nullable Key var1);
}

