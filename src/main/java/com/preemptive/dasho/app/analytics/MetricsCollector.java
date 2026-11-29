package com.preemptive.dasho.app.analytics;

import java.util.Date;

public interface MetricsCollector {
    public int getMaxAttempts(int var1, long var2);

    public int getResetAttemptCount(int var1);

    public boolean isAllowed();

    public void recordResult(boolean var1);

    public boolean isNewerThan(Date var1, int var2);
}
