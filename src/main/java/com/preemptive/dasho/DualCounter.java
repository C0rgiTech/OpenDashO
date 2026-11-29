package com.preemptive.dasho;

import com.preemptive.dasho.LongCounter;
import com.preemptive.dasho.ProgressTracker;

public class DualCounter
implements ProgressTracker {
    private final LongCounter primaryCounter;
    private final LongCounter secondaryCounter;
    private long primaryCount = 0L;
    private long secondaryCount = 0L;

    public DualCounter(LongCounter param1, LongCounter param2) {
        this.primaryCounter = param1;
        this.secondaryCounter = param2;
    }

    public void incrementPrimary() {
        ++this.primaryCount;
    }

    public void incrementSecondary() {
        ++this.secondaryCount;
    }
}

