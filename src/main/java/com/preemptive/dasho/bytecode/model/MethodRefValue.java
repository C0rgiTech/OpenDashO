package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.android.dex.DiagnosticMessage2;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PriorityValue;
import javax.annotation.Nullable;

public interface MethodRefValue
extends PriorityValue {
    public DiagnosticMessage2 getMethodReference();

    public int hashCode();

    public boolean equals(@Nullable Object var1);

    @Override
    public int compareTo(@NonNull PriorityValue var1);
}
