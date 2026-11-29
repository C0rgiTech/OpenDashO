package com.preemptive.dasho;

import com.preemptive.dasho.Cancellable;

public interface HttpExecutionAware {
    public boolean isCommitted();

    public void setCancellable(Cancellable var1);
}

