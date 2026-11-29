package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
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
