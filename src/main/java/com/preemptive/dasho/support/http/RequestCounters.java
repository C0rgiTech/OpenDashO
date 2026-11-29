package com.preemptive.dasho.support.http;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAccumulator;
import java.util.concurrent.atomic.LongAdder;

public class RequestCounters {
    private final LongAccumulator peakCounter = new LongAccumulator(Math::max, 0L);
    private final AtomicLong currentCounter = new AtomicLong();
    private final LongAdder totalCounter = new LongAdder();

    public long recordRequest() {
        long v1 = this.currentCounter.incrementAndGet();
        this.totalCounter.increment();
        this.peakCounter.accumulate(v1);
        return v1;
    }

    public long recordRelease() {
        return this.currentCounter.decrementAndGet();
    }

    public long getPeak() {
        return this.peakCounter.get();
    }

    public long getCurrent() {
        return this.currentCounter.get();
    }

    public long getTotal() {
        return this.totalCounter.sum();
    }

    public String toString() {
        return String.format("%s@%x{c=%d,m=%d,t=%d}", this.getClass().getSimpleName(), this.hashCode(), this.getCurrent(), this.getPeak(), this.getTotal());
    }
}
