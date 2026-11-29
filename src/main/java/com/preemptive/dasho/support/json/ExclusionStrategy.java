package com.preemptive.dasho.support.json;

import com.preemptive.dasho.bytecode.model.FieldHandle;

public interface ExclusionStrategy {
    public boolean shouldSkipField(FieldHandle var1);

    public boolean shouldSkipClass(Class<?> var1);
}
