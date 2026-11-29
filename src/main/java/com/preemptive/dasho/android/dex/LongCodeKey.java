package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import javax.annotation.Nullable;

public interface LongCodeKey
extends PriorityValue {
    public long getLongCode();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    public int compareToKey(@NonNull PriorityValue var1);
}
