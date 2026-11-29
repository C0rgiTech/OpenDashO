package com.preemptive.dasho;

import javax.annotation.Nullable;

public interface VariableNameInfo {
    @Nullable
    public String getOwner();

    @Nullable
    public String getName();

    @Nullable
    public String getDescriptor();
}

