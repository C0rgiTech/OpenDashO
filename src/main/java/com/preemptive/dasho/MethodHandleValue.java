package com.preemptive.dasho;

import com.preemptive.dasho.IndexedTypeItem;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import javax.annotation.Nullable;

public interface MethodHandleValue
extends PriorityValue {
    @NonNull
    public IndexedTypeItem getMethodHandle();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    @Override
    public int compareTo(@NonNull PriorityValue var1);
}

