package com.preemptive.dasho;

import com.preemptive.dasho.KeyIndexTable;
import javax.annotation.Nullable;

public interface KeyIndexLookup<Key>
extends KeyIndexTable<Key> {
    public int getItemIndex(@Nullable Key var1);
}

