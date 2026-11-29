package com.preemptive.dasho.support.text;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import javax.annotation.Nullable;

public interface StringValue
extends PriorityValue {
    @NonNull
    public String getString();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    @Override
    public int compareTo(@NonNull PriorityValue var1);
}
