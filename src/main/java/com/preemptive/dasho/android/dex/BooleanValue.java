package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import javax.annotation.Nullable;

public interface BooleanValue
extends PriorityValue {
    public boolean getBoolean();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    public int hashElement(@NonNull PriorityValue var1);
}
