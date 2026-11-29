package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.support.concurrent.ContextSnapshot;
import com.preemptive.dasho.support.collections.UniqueIdGenerator;

public interface ProgressReporterAdapter {
    public void setIndeterminate(boolean var1);

    public void setCancelable(boolean var1);

    public UniqueIdGenerator getProgressBar();

    public void updateProgress(ContextSnapshot var1);

    public void start();

    public void stop();

    public int getResponseCode();

    public void sendPacket(AbstractReportElement var1);
}
