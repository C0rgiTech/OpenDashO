package com.preemptive.dasho.support.collections;

import com.preemptive.dasho.support.logging.LongCounter;

public class LongAccumulator
implements LongCounter {
    private long total = 0L;

    public void add(long param1) {
        this.total += param1;
    }
}
