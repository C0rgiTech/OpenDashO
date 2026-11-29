package com.preemptive.dasho;

import com.preemptive.dasho.LongCounter;

public class LongAccumulator
implements LongCounter {
    private long total = 0L;

    public void add(long param1) {
        this.total += param1;
    }
}

