package com.preemptive.dasho.support.concurrent;

import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import com.preemptive.dasho.support.http.server.ScheduledTaskExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

public abstract class TimeoutMonitor {
    private static final Logger timeoutConfig = ResourceLoader.getLogger(TimeoutMonitor.class);
    private final ScheduledTaskExecutor timeoutException;
    private final AtomicReference<ScheduledTaskExecutor.ScheduledTask> state = new AtomicReference();
    private volatile long startTime;
    private volatile long limit = System.nanoTime();

    public TimeoutMonitor(ScheduledTaskExecutor param1) {
        this.timeoutException = param1;
    }

    public long getTimeout() {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - this.limit);
    }

    public long getCreatedTimestamp() {
        return this.startTime;
    }

    public void setCreatedTime(long param1) {
        long v3 = this.startTime;
        this.startTime = param1;
        if (v3 > 0L) {
            if (v3 <= param1) {
                return;
            }
            this.checkTimeout();
        }
        if (!this.isOpen()) return;
        this.stop();
    }

    public void start() {
        this.limit = System.nanoTime();
    }

    private final void reset() {
        long v1 = this.getElapsed();
        if (v1 < 0L) return;
        this.setStartTime(v1 > 0L ? v1 : this.getCreatedTimestamp());
    }

    private final void setStartTime(long param1) {
        ScheduledTaskExecutor.ScheduledTask v4;
        ScheduledTaskExecutor.ScheduledTask v3 = null;
        if (this.isOpen() && param1 > 0L && this.timeoutException != null) {
            v3 = this.timeoutException.schedule(this::reset, param1, TimeUnit.MILLISECONDS);
        }
        if ((v4 = (ScheduledTaskExecutor.ScheduledTask)this.state.getAndSet(v3)) == null) {
            return;
        }
        v4.cancel();
    }

    private final void stop() {
        if (this.startTime > 0L) {
            this.reset();
        }
    }

    public void onClosed() {
        this.checkTimeout();
    }

    private final void checkTimeout() {
        ScheduledTaskExecutor.ScheduledTask v1 = this.state.getAndSet(null);
        if (v1 != null) {
            v1.cancel();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public long getElapsed() {
        if (!this.isOpen()) return -1L;
        long v1 = this.limit;
        long v3 = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - v1);
        long v5 = this.getCreatedTimestamp();
        long v7 = v5 - v3;
        if (timeoutConfig.isDebugEnabled()) {
            timeoutConfig.debug("{} idle timeout check, elapsed: {} ms, remaining: {} ms", this, v3, v7);
        }
        if (v5 > 0L && v7 <= 0L) {
            block6: {
                if (timeoutConfig.isDebugEnabled()) {
                    timeoutConfig.debug("{} idle timeout expired", this);
                }
                try {
                    this.onFillInterestedFailed(new TimeoutException("Idle timeout expired: " + v3 + "/" + v5 + " ms"));
                    break block6;
                }
                catch (Throwable v9) {
                    this.start();
                    throw v9;
                }
            }
            this.start();
        }
        if (v7 < 0L) {
            return 0L;
        }
        long l = v7;
        return l;
    }

    public abstract void onFillInterestedFailed(TimeoutException var1);

    public abstract boolean isOpen();
}
