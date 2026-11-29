package com.preemptive.dasho;

import com.preemptive.dasho.FieldReference2;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import javax.annotation.Nullable;

public interface FieldRefHolder
extends PriorityValue {
    @NonNull
    public FieldReference2 getFieldReference();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    @Override
    public int compareTo(@NonNull PriorityValue var1);
}

