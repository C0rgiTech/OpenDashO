package org.eclipse.jetty.util.component;

import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import com.preemptive.dasho.support.text.StringCache;
import com.preemptive.dasho.support.time.Uptime;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;

@ManagedObject(value="Abstract Implementation of LifeCycle")
public abstract class AbstractLifeCycle
implements LifeCycle {
    private static final Logger LOG = ResourceLoader.getLogger(AbstractLifeCycle.class);
    private final CopyOnWriteArrayList<LifeCycle.Listener> _eventListeners = new CopyOnWriteArrayList();
    private final Object _lock = new Object();
    private volatile int state = 0;
    private long stopTimeout = 30000L;

    public void doStart() throws Exception {
    }

    public void doStop22() throws Exception {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void start() throws Exception {
        var v1 = this._lock;
        synchronized (v1) {
            try {
                if (this.state == 2) return;
                if (this.state == 1) {
                    return;
                }
            }
            catch (Throwable v2) {
                this.setFailed(v2);
                throw v2;
            }
            {
                this.setStarting();
                this.doStart();
                this.setStarted();
                return;
            }
        }
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void stop() throws Exception {
        var v1 = this._lock;
        synchronized (v1) {
            try {
                if (this.state == 3) return;
                if (this.state == 0) {
                    return;
                }
            }
            catch (Throwable v2) {
                this.setFailed(v2);
                throw v2;
            }
            {
                this.setStopping();
                this.doStop22();
                this.setStopped();
                return;
            }
        }
    }

    @Override
    public boolean isRunning() {
        int v1 = this.state;
        return v1 == 2 || v1 == 1;
    }

    @Override
    public boolean isStarted() {
        if (this.state != 2) return false;
        return true;
    }

    @Override
    public boolean isStarting() {
        return this.state == 1;
    }

    @Override
    public boolean isStopping() {
        if (this.state != 3) return false;
        return true;
    }

    @Override
    public boolean isStopped() {
        return this.state == 0;
    }

    @Override
    public boolean isFailed() {
        if (this.state != -1) return false;
        return true;
    }

    public void addEventListener(LifeCycle.Listener param1) {
        this._eventListeners.add(param1);
    }

    public void removeEventListener(LifeCycle.Listener param1) {
        this._eventListeners.remove(param1);
    }

    @ManagedAttribute(value="Lifecycle State for this instance", readonly=true)
    public String getState() {
        switch (this.state) {
            case 2: {
                return "STARTED";
            }
            default: {
                return null;
            }
            case 1: {
                return "STARTING";
            }
            case 0: {
                return "STOPPED";
            }
            case -1: {
                return "FAILED";
            }
            case 3: 
        }
        return "STOPPING";
    }

    public static String getStateFor(LifeCycle param0) {
        if (param0.isStarting()) {
            return "STARTING";
        }
        if (param0.isStarted()) {
            return "STARTED";
        }
        if (param0.isStopping()) {
            return "STOPPING";
        }
        if (!param0.isStopped()) {
            return "FAILED";
        }
        return "STOPPED";
    }

    private final void setStarted() {
        this.state = 2;
        if (LOG.isDebugEnabled()) {
            LOG.debug("STARTED @{}ms {}", Uptime.currentUptime(), this);
        }
        for (LifeCycle.Listener v2 : this._eventListeners) {
            v2.lifeCycleStarted(this);
        }
    }

    private final void setStarting() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("starting {}", this);
        }
        this.state = 1;
        Iterator<LifeCycle.Listener> v1 = this._eventListeners.iterator();
        while (v1.hasNext()) {
            LifeCycle.Listener v2 = v1.next();
            v2.lifeCycleStarting(this);
        }
        return;
    }

    private final void setStopping() {
        if (LOG.isDebugEnabled()) {
            LOG.debug("stopping {}", this);
        }
        this.state = 3;
        for (LifeCycle.Listener v2 : this._eventListeners) {
            v2.lifeCycleStopping(this);
        }
    }

    private final void setStopped() {
        this.state = 0;
        if (LOG.isDebugEnabled()) {
            LOG.debug("{} {}", "STOPPED", this);
        }
        Iterator<LifeCycle.Listener> v1 = this._eventListeners.iterator();
        while (v1.hasNext()) {
            LifeCycle.Listener v2 = v1.next();
            v2.lifeCycleStopped(this);
        }
        return;
    }

    private final void setFailed(Throwable param1) {
        this.state = -1;
        if (LOG.isDebugEnabled()) {
            LOG.warnWithError("FAILED " + this + ": " + param1, param1);
        }
        Iterator<LifeCycle.Listener> v2 = this._eventListeners.iterator();
        while (v2.hasNext()) {
            LifeCycle.Listener v3 = v2.next();
            v3.lifeCycleFailure(this, param1);
        }
        return;
    }

    @ManagedAttribute(value="The stop timeout in milliseconds")
    public long getStopTimeout() {
        return this.stopTimeout;
    }

    public void setStopTimeout(long param1) {
        this.stopTimeout = param1;
    }

    public String toString() {
        String v1 = this.getClass().getSimpleName();
        if (StringCache.isAscii(v1) && this.getClass().getSuperclass() != null) {
            v1 = this.getClass().getSuperclass().getSimpleName();
        }
        return String.format("%s@%x{%s}", v1, this.hashCode(), this.getState());
    }
}

