package com.preemptive.dasho.android.dex;

import javax.annotation.Nullable;

public interface KeyIndexLookup<Key>
extends KeyIndexTable<Key> {
    public int getItemIndex(@Nullable Key var1);
}
