package com.preemptive.dasho;

import com.preemptive.dasho.DexReference;
import com.preemptive.dasho.NonNull;
import javax.annotation.Nullable;

public interface IndexedTypeItem
extends DexReference,
Comparable<IndexedTypeItem> {
    public int getMethodHandleType();

    @NonNull
    public DexReference getMemberReference();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    @Override
    public int compareTo(@NonNull IndexedTypeItem var1);
}

