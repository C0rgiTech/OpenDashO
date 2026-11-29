package com.preemptive.dasho;

import com.preemptive.dasho.AbstractLifeCycle;
import com.preemptive.dasho.AsyncOperationListener;
import com.preemptive.dasho.BlockingAware;

public abstract class AbstractTask
extends AbstractLifeCycle {
    public final AsyncOperationListener taskState;

    public AbstractTask(AsyncOperationListener param1) {
        this.taskState = param1;
    }

    @Override
    public BlockingAware.BlockingBehavior getExecutorMode() {
        return this.taskState.getExecutorMode();
    }

    @Override
    public void completed() {
        this.taskState.onComplete();
    }

    @Override
    public void failed(Throwable param1) {
        this.taskState.onFailure(param1);
    }

    @Override
    public String toString() {
        return String.format("%s@%x", this.getClass().getSimpleName(), this.hashCode());
    }
}

