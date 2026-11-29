package com.preemptive.dasho.support.logging;

public interface ProgressEventListener {
    public boolean isProcessRunning();

    public boolean isRequestTransmitted();

    public boolean isProcessComplete();

    public boolean isProcessCancelled();

    public void processStart(Object var1);

    public void processData(Object var1);

    public void processFailure(Object var1, Throwable var2);

    public void processComplete(Object var1);

    public void processSuccess(Object var1);

    public void processError(Object var1, Throwable var2);

    public void processResponse(Object var1);

    public void processException(Object var1, Throwable var2);
}
