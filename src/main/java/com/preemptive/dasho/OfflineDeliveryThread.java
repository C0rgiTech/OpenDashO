package com.preemptive.dasho;

import com.preemptive.dasho.DownloadCacheAdapter;
import com.preemptive.dasho.LogAdapter;
import com.preemptive.dasho.MetricsCollector;
import com.preemptive.dasho.RuntimeContext;
import com.preemptive.dasho.SupportKitLoader;

public class OfflineDeliveryThread
extends Thread {
    private static final String THREAD_NAME_PREFIX = "PA-OfflineDelivery@";
    private final RuntimeContext session = SupportKitLoader.getSupportKit();
    private final LogAdapter logger = this.session.getService();
    private final DownloadCacheAdapter channel;
    public final DownloadCacheAdapter.HashCodeHolder listener;
    public boolean running;
    private int delayStep = 500;
    private int minDelay = 2000;
    private int maxDelay = 300000;
    private int currentDelay = 30000;

    public OfflineDeliveryThread(String param1, DownloadCacheAdapter.HashCodeHolder param2, MetricsCollector param3) {
        this.channel = this.session.createCacheStore(param1, param3);
        this.listener = param2;
        this.setName("PA-OfflineDelivery@" + this.hashCode());
        this.setPriority(2);
        this.setDaemon(true);
    }

    public synchronized void stopDelivery() {
        this.running = false;
        this.notify();
    }

    public synchronized void start() {
        if (this.channel == null) {
            return;
        }
        this.running = true;
        super.start();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    public void run() {
        while (true) {
            OfflineDeliveryThread v1 = this;
            // MONITORENTER : v1
            if (!this.running) {
                // MONITOREXIT : v1
                return;
            }
            OfflineDeliveryThread offlineDeliveryThread = this;
            offlineDeliveryThread.adjustDelay(offlineDeliveryThread.channel.deleteMatching(this.listener));
        }
    }

    public void adjustDelay(int param1) {
        switch (param1) {
            case -2: 
            case -1: {
                this.currentDelay = Math.min(this.currentDelay + this.delayStep, this.maxDelay);
                OfflineDeliveryThread offlineDeliveryThread = this;
                offlineDeliveryThread.waitForNextPoll(offlineDeliveryThread.currentDelay);
                return;
            }
            case 1: {
                this.currentDelay = Math.max(this.minDelay, this.currentDelay - this.delayStep);
                OfflineDeliveryThread offlineDeliveryThread = this;
                offlineDeliveryThread.waitForNextPoll(offlineDeliveryThread.minDelay);
                return;
            }
        }
        this.waitForNextPoll(this.currentDelay);
    }

    private final synchronized void waitForNextPoll(int param1) {
        if (!this.running) {
            return;
        }
        try {
            this.wait(param1);
            return;
        }
        catch (InterruptedException v2) {
            this.logger.fine(v2.toString());
            return;
        }
    }
}

