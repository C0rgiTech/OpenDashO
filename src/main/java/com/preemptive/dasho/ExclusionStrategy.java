package com.preemptive.dasho;

import com.preemptive.dasho.FieldHandle;

public interface ExclusionStrategy {
    public boolean shouldSkipField(FieldHandle var1);

    public boolean shouldSkipClass(Class<?> var1);
}

