package com.preemptive.dasho.support.logging;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAccumulator;
import java.util.concurrent.atomic.LongAdder;

public class DurationStatistics {
    private final LongAccumulator max = new LongAccumulator(Math::max, 0L);
    private final AtomicLong total = new AtomicLong();
    private final AtomicLong count = new AtomicLong();
    private final LongAdder squaredDeviations = new LongAdder();

    public void record(long param1) {
        long v3 = this.total.addAndGet(param1);
        long v5 = this.count.incrementAndGet();
        if (v5 > 1L) {
            long v7 = v3 * 10L / v5;
            long v9 = param1 * 10L - v7;
            this.squaredDeviations.add(v9 * v9);
        }
        this.max.accumulate(param1);
    }

    public long getMax() {
        return this.max.get();
    }

    public long getTotal() {
        return this.total.get();
    }

    public long getCount() {
        return this.count.get();
    }

    public double getStandardDeviation() {
        long v1 = this.squaredDeviations.sum();
        long v3 = this.getCount();
        if (v3 <= 1L) return 0.0;
        double d = (double)v1 / 100.0 / (double)(v3 - 1L);
        return d;
    }

    public double getVariance() {
        return Math.sqrt(this.getStandardDeviation());
    }

    public String toString() {
        return String.format("%s@%x{count=%d,mean=%d,total=%d,stddev=%f}", this.getClass().getSimpleName(), this.hashCode(), this.getCount(), this.getMax(), this.getTotal(), this.getVariance());
    }
}
