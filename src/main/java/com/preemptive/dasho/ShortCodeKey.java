package com.preemptive.dasho;

import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import javax.annotation.Nullable;

public interface ShortCodeKey
extends PriorityValue {
    public short getShortCode();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    public int compareToKey(@NonNull PriorityValue var1);
}

