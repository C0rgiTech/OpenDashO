package com.preemptive.dasho;

import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ScheduledExecutorScheduler2;
import com.preemptive.dasho.ScheduledTaskExecutor;
import com.preemptive.dasho.SessionHandler;
import com.preemptive.dasho.SessionIdManager;
import com.preemptive.dasho.SessionIdManager2;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.AbstractLifeCycle;

@ManagedObject
public class SessionHouseKeeper
extends AbstractLifeCycle {
    private static final Logger LOG = ResourceLoader.getNamedLogger("org.eclipse.jetty.server.session");
    public SessionIdManager sessionIdManager;
    public ScheduledTaskExecutor scheduler;
    public ScheduledTaskExecutor.ScheduledTask scavengeTask;
    public ScavengeTask sessionCache;
    public boolean started = false;
    private long scavengeInterval = 600000L;

    public void setSessionIdManager(SessionIdManager param1) {
        if (this.isStarted()) {
            throw new IllegalStateException("HouseKeeper started");
        }
        this.sessionIdManager = param1;
    }

    @Override
    public void doStart() throws Exception {
        if (this.sessionIdManager == null) {
            throw new IllegalStateException("No SessionIdManager for Housekeeper");
        }
        this.setScavengeInterval(this.getScavengeInterval());
        super.doStart();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void scheduleScavenging() throws Exception {
        SessionHouseKeeper v1 = this;
        synchronized (v1) {
            if (this.scheduler == null) {
                if (this.sessionIdManager instanceof SessionIdManager2) {
                    this.scheduler = ((SessionIdManager2)this.sessionIdManager).getSessionHouseKeeper().getBean(ScheduledTaskExecutor.class);
                }
                if (this.scheduler == null) {
                    this.scheduler = new ScheduledExecutorScheduler2(String.format("Session-HouseKeeper-%x", this.hashCode()), false);
                    this.started = true;
                    this.scheduler.start();
                    if (LOG.isDebugEnabled()) {
                        LOG.debug("Using own scheduler for scavenging", new Object[0]);
                    }
                } else if (!this.scheduler.isStarted()) {
                    throw new IllegalStateException("Shared scheduler not started");
                }
            }
            if (this.scavengeTask != null) {
                this.scavengeTask.cancel();
            }
            if (this.sessionCache == null) {
                this.sessionCache = new ScavengeTask();
            }
            LOG.info("{} Scavenging every {}ms", this.sessionIdManager.getWorkerName(), this.scavengeInterval);
            this.scavengeTask = this.scheduler.schedule(this.sessionCache, this.scavengeInterval, TimeUnit.MILLISECONDS);
            return;
        }
    }

    public void stopScavenging() throws Exception {
        SessionHouseKeeper v1 = this;
        synchronized (v1) {
            if (this.scavengeTask != null) {
                this.scavengeTask.cancel();
                LOG.info("{} Stopped scavenging", this.sessionIdManager.getWorkerName());
            }
            this.scavengeTask = null;
            if (this.started && this.scheduler != null) {
                this.started = false;
                this.scheduler.stop();
                this.scheduler = null;
            }
            this.sessionCache = null;
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void doStop22() throws Exception {
        SessionHouseKeeper v1 = this;
        synchronized (v1) {
            this.stopScavenging();
            this.scheduler = null;
        }
        super.doStop22();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void setScavengeInterval(long param1) throws Exception {
        SessionHouseKeeper v3 = this;
        synchronized (v3) {
            if (!this.isStarted() && !this.isStarting()) {
                this.scavengeInterval = param1 * 1000L;
            } else if (param1 <= 0L) {
                this.scavengeInterval = 0L;
                LOG.info("{} Scavenging disabled", this.sessionIdManager.getWorkerName());
                this.stopScavenging();
            } else {
                if (param1 < 10L) {
                    LOG.debug2("{} Short interval of {}sec for session scavenging.", this.sessionIdManager.getWorkerName(), param1);
                }
                this.scavengeInterval = param1 * 1000L;
                long v4 = this.scavengeInterval / 10L;
                if (System.currentTimeMillis() % 2L == 0L) {
                    this.scavengeInterval += v4;
                }
                if (!this.isStarting()) {
                    if (!this.isStarted()) return;
                }
                this.scheduleScavenging();
            }
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @ManagedAttribute(value="secs between scavenge cycles", readonly=true)
    public long getScavengeInterval() {
        SessionHouseKeeper v1 = this;
        synchronized (v1) {
            return this.scavengeInterval / 1000L;
        }
    }

    public void scavengeSessions() {
        if (this.isStopping() || this.isStopped()) {
            return;
        }
        if (LOG.isDebugEnabled()) {
            LOG.debug("{} scavenging sessions", this.sessionIdManager.getWorkerName());
        }
        Iterator<SessionHandler> v1 = this.sessionIdManager.getContexts().iterator();
        while (v1.hasNext()) {
            SessionHandler v2 = v1.next();
            if (v2 == null) continue;
            try {
                v2.initialize();
            }
            catch (Exception v3) {
                LOG.debug(v3);
                continue;
            }
            break;
        }
        return;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public String toString() {
        SessionHouseKeeper v1 = this;
        synchronized (v1) {
            return super.toString() + "[interval=" + this.scavengeInterval + ", ownscheduler=" + this.started + "]";
        }
    }

    public static /* synthetic */ long getScavengeDelay(SessionHouseKeeper param0) {
        return param0.scavengeInterval;
    }

    protected class ScavengeTask
    implements Runnable {
        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         * Converted monitor instructions to comments
         * Lifted jumps to return sites
         */
        public void run() {
            SessionHouseKeeper.this.scavengeSessions();
        }
    }
}

