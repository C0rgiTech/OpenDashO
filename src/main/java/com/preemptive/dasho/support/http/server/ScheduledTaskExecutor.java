package com.preemptive.dasho.support.http.server;

import java.util.concurrent.TimeUnit;
import org.eclipse.jetty.util.component.LifeCycle;

public interface ScheduledTaskExecutor
extends LifeCycle {
    public ScheduledTask schedule(Runnable var1, long var2, TimeUnit var4);

    public static interface ScheduledTask {
        public boolean cancel();
    }
}
