package com.preemptive.dasho.support.concurrent;

import com.preemptive.dasho.bytecode.constantpool.PoolEntry;

public interface CacheRemovalListener<T, C> {
    public void onPromiseReady(PoolEntry<T, C> var1);
}
