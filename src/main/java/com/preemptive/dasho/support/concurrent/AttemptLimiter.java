package com.preemptive.dasho.support.concurrent;

import com.preemptive.dasho.app.analytics.MetricsCollector;
import java.util.Date;

public class AttemptLimiter
implements MetricsCollector {
    private final int maxAttempts;
    private int resetThreshold;
    private int attemptCount;
    private long lockoutMillis;
    private long lockedUntil;
    private long graceSeconds;
    private int graceAttemptLimit;

    public AttemptLimiter(int param1) {
        if (param1 <= 0) {
            throw new IllegalArgumentException();
        }
        this.maxAttempts = param1;
        this.resetThreshold = 10;
        this.attemptCount = 0;
        this.lockoutMillis = 60000L;
        this.graceSeconds = 259200L;
        this.graceAttemptLimit = 150;
    }

    public int getMaxAttempts(int param1, long param2) {
        return this.maxAttempts;
    }

    public int getResetAttemptCount(int param1) {
        return 0;
    }

    public boolean isAllowed() {
        if (this.attemptCount < this.resetThreshold) return true;
        if (this.resetThreshold <= 0) return true;
        if (this.lockedUntil > System.currentTimeMillis()) return false;
        return true;
    }

    public void recordResult(boolean param1) {
        if (param1) {
            this.attemptCount = 0;
            this.lockedUntil = -1L;
            return;
        }
        ++this.attemptCount;
        if (this.attemptCount < this.resetThreshold) return;
        if (this.resetThreshold <= 0) return;
        if (this.lockoutMillis <= 0L) {
            this.lockedUntil = Long.MAX_VALUE;
            return;
        }
        this.lockedUntil = System.currentTimeMillis() + this.lockoutMillis;
    }

    public boolean isNewerThan(Date param1, int param2) {
        long v3;
        return param2 >= this.graceAttemptLimit && param1 != null && (v3 = param1.getTime() + this.graceSeconds * 1000L) <= System.currentTimeMillis();
    }
}
