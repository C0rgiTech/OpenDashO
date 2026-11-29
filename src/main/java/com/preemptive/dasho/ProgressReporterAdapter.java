package com.preemptive.dasho;

import com.preemptive.dasho.AbstractReportElement;
import com.preemptive.dasho.ContextSnapshot;
import com.preemptive.dasho.UniqueIdGenerator;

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

