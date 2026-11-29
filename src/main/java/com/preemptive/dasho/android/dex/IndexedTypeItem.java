package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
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
