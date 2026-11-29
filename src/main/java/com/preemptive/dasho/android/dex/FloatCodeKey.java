package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import javax.annotation.Nullable;

public interface FloatCodeKey
extends PriorityValue {
    public float getFloatCode();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    public int compareToKey(@NonNull PriorityValue var1);
}
