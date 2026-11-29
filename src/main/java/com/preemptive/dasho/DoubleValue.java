package com.preemptive.dasho;

import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import javax.annotation.Nullable;

public interface DoubleValue
extends PriorityValue {
    public double getDouble();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    @Override
    public int compareTo(@NonNull PriorityValue var1);
}

