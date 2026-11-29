package com.preemptive.dasho.gui.controls;

import javax.swing.SwingUtilities;

public class UiSyncThread
extends Thread {
    private final Thread target;
    private final Runnable task;

    public UiSyncThread(Thread param1, Runnable param2) {
        this.setPriority(1);
        this.target = param1;
        this.task = param2;
        this.setName("DashO.UISyncThread@" + this.hashCode());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void run() {
        Thread v1 = this.target;
        synchronized (v1) {
            Exception v222 = null;
            boolean v225 = false;
            try {
                this.target.join();
            }
            catch (InterruptedException v223) {
                v222 = v223;
                try {
                    SwingUtilities.invokeAndWait(this.task);
                    return;
                }
                catch (Exception v224) {
                    v225 = true;
                }
            }
            catch (Throwable v3) {
                try {
                    SwingUtilities.invokeAndWait(this.task);
                }
                catch (Exception v4) {
                    v4.printStackTrace();
                }
                throw v3;
            }
            if (!v225) {
                try {
                    SwingUtilities.invokeAndWait(this.task);
                    return;
                }
                catch (Exception exception) {
                }
            }
            if (v222 != null) {
                v222.printStackTrace();
            }
        }
    }
}
