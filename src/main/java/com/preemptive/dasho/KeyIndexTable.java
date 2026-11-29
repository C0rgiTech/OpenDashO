package com.preemptive.dasho;

import com.preemptive.dasho.NonNull;
import java.util.Collection;
import java.util.Map;

public interface KeyIndexTable<Key> {
    public int getIndex(@NonNull Key var1);

    @NonNull
    public Collection<? extends Map.Entry<? extends Key, Integer>> getEntries();
}

