package com.preemptive.dasho;

public interface ClassLoadingAware {
    public boolean canLoad(Class<?> var1);

    public boolean isLoadedByDelegation(Class<?> var1);
}

