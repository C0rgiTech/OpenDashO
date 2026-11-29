package com.preemptive.dasho;

import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import javax.annotation.Nullable;

public interface ComparableAnnotation
extends PriorityValue {
    public int hashCode();

    public boolean equals(@Nullable Object var1);

    public int comparePriority(@NonNull PriorityValue var1);

    @Override
    public default int compareTo(PriorityValue param1) {
        return this.comparePriority(param1);
    }
}
