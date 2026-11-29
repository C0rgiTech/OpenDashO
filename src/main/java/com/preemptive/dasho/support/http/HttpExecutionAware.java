package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.concurrent.Cancellable;

public interface HttpExecutionAware {
    public boolean isCommitted();

    public void setCancellable(Cancellable var1);
}
