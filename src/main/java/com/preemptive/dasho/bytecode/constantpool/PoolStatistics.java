package com.preemptive.dasho.bytecode.constantpool;

import java.io.Serializable;

public class PoolStatistics
implements Serializable {
    private static final long serialVersionUID = -2807686144795228544L;
    private final int leasedCount;
    private final int pendingCount;
    private final int availableCount;
    private final int maxCount;

    public PoolStatistics(int param1, int param2, int param3, int param4) {
        this.leasedCount = param1;
        this.pendingCount = param2;
        this.availableCount = param3;
        this.maxCount = param4;
    }

    public int getLeasedCount() {
        return this.leasedCount;
    }

    public int getAvailableCount() {
        return this.availableCount;
    }

    public int getMaxCount() {
        return this.maxCount;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder();
        v1.append("[leased: ");
        v1.append(this.leasedCount);
        v1.append("; pending: ");
        v1.append(this.pendingCount);
        v1.append("; available: ");
        v1.append(this.availableCount);
        v1.append("; max: ");
        v1.append(this.maxCount);
        v1.append("]");
        return v1.toString();
    }
}
