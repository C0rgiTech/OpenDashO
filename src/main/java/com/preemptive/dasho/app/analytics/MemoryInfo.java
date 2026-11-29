package com.preemptive.dasho.app.analytics;

public final class MemoryInfo {
    public final int totalMemory;
    public final int capacity;
    public final int speed;

    public MemoryInfo(int param1, int param2, int param3) {
        this.totalMemory = param1;
        this.capacity = param2;
        this.speed = param3;
    }
}
