package com.preemptive.dasho.app.analytics;

public final class GraphicsDeviceInfo {
    public final String idString;
    public final long colorCount;
    public final long availableAcceleratedMemory;

    public GraphicsDeviceInfo(String param1, long param2, long param4) {
        this.idString = param1;
        this.colorCount = param2;
        this.availableAcceleratedMemory = param4;
    }
}
