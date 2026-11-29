package com.preemptive.dasho;

import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import javax.annotation.Nullable;

public interface BooleanValue
extends PriorityValue {
    public boolean getBoolean();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    public int hashElement(@NonNull PriorityValue var1);
}

