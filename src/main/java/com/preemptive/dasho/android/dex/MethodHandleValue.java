package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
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
