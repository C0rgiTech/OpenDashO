package com.preemptive.dasho.app.analytics;

public final class MemoryUsage {
    public final long availableMemory;
    public final long usedMemory;

    public MemoryUsage(long param1, long param3) {
        this.availableMemory = param1;
        this.usedMemory = param3;
    }
}
