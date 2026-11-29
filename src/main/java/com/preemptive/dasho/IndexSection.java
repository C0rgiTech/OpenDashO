package com.preemptive.dasho;

import com.preemptive.dasho.NonNull;
import java.util.Collection;
import java.util.Map;

public interface IndexSection<Key> {
    public int indexOf(@NonNull Key var1);

    @NonNull
    public Collection<? extends Map.Entry<? extends Key, Integer>> getMapperEntries();

    public int size();
}

