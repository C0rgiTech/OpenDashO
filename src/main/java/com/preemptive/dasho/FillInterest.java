package com.preemptive.dasho;

import com.preemptive.dasho.AsyncOperationListener;
import com.preemptive.dasho.BlockingAware;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import java.io.IOException;
import java.nio.channels.ClosedChannelException;
import java.nio.channels.ReadPendingException;
import java.util.concurrent.atomic.AtomicReference;

public abstract class FillInterest {
    private static final Logger LOG = ResourceLoader.getLogger(FillInterest.class);
    private final AtomicReference<AsyncOperationListener> interested = new AtomicReference<AsyncOperationListener>(null);

    public void register(AsyncOperationListener param1) throws ReadPendingException {
        if (!this.tryRegister(param1)) {
            LOG.debug2("Read pending for {} prevented {}", this.interested, param1);
            throw new ReadPendingException();
        }
    }

    public boolean tryRegister(AsyncOperationListener param1) {
        if (param1 == null) {
            throw new IllegalArgumentException();
        }
        if (!this.interested.compareAndSet(null, param1)) {
            return false;
        }
        if (LOG.isDebugEnabled()) {
            LOG.debug("interested {}", this);
        }
        try {
            this.onEvent();
            return true;
        }
        catch (Throwable v2) {
            this.onFail(v2);
            return true;
        }
    }

    public boolean fillable() {
        AsyncOperationListener v1;
        if (LOG.isDebugEnabled()) {
            LOG.debug("fillable {}", this);
        }
        if ((v1 = this.interested.get()) != null && this.interested.compareAndSet(v1, null)) {
            v1.onComplete();
            return true;
        }
        if (!LOG.isDebugEnabled()) return false;
        LOG.debug("{} lost race {}", this, v1);
        return false;
    }

    public boolean isInterested() {
        if (this.interested.get() == null) return false;
        return true;
    }

    public BlockingAware.BlockingBehavior getState() {
        AsyncOperationListener v1 = this.interested.get();
        return BlockingAware.behaviorOf(v1);
    }

    public boolean onFail(Throwable param1) {
        AsyncOperationListener v2;
        if (LOG.isDebugEnabled()) {
            LOG.debugThrowableMessage("onFail " + this, param1);
        }
        if ((v2 = this.interested.get()) != null && this.interested.compareAndSet(v2, null)) {
            v2.onFailure(param1);
            return true;
        }
        return false;
    }

    public void onClose() {
        AsyncOperationListener v1;
        if (LOG.isDebugEnabled()) {
            LOG.debug("onClose {}", this);
        }
        if ((v1 = this.interested.get()) == null || !this.interested.compareAndSet(v1, null)) {
            return;
        }
        v1.onFailure(new ClosedChannelException());
    }

    public String toString() {
        return String.format("FillInterest@%x{%s}", this.hashCode(), this.interested.get());
    }

    public String toStateString() {
        if (this.interested.get() != null) return "FI";
        return "-";
    }

    public abstract void onEvent() throws IOException;
}

