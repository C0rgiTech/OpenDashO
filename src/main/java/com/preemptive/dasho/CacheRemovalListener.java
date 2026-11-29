package com.preemptive.dasho;

import com.preemptive.dasho.PoolEntry;

public interface CacheRemovalListener<T, C> {
    public void onPromiseReady(PoolEntry<T, C> var1);
}

