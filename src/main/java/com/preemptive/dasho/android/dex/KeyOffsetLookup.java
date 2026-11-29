package com.preemptive.dasho.android.dex;

import javax.annotation.Nullable;

public interface KeyOffsetLookup<Key>
extends IndexSection<Key> {
    public int getItemOffset(@Nullable Key var1);
}
