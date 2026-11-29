package com.preemptive.dasho.app.analytics;

public final class DiskVolumeInfo {
    public final String volumePath;
    public final long totalSpace;
    public final long freeSpace;

    public DiskVolumeInfo(String param1, long param2, long param4) {
        this.volumePath = param1;
        this.totalSpace = param2;
        this.freeSpace = param4;
    }
}
