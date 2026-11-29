package com.preemptive.dasho;

import com.preemptive.dasho.DiagnosticMessage2;
import com.preemptive.dasho.NonNull;
import com.preemptive.dasho.PriorityValue;
import javax.annotation.Nullable;

public interface MethodRefValue
extends PriorityValue {
    public DiagnosticMessage2 getMethodReference();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    @Override
    public int compareTo(@NonNull PriorityValue var1);
}

