package com.preemptive.dasho;

import com.preemptive.dasho.ScheduledTaskExecutor;
import com.preemptive.dasho.StringCache;
import java.io.IOException;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.annotation.Name;
import org.eclipse.jetty.util.component.AbstractLifeCycle;
import org.eclipse.jetty.util.component.Dumpable;

@ManagedObject
public class ScheduledExecutorScheduler2
extends AbstractLifeCycle
implements ScheduledTaskExecutor,
Dumpable {
    private final String name;
    private final boolean daemon;
    private final ClassLoader classLoader;
    private final ThreadGroup threadGroup;
    private final int threads;
    private final AtomicInteger threadCount = new AtomicInteger();
    private volatile ScheduledThreadPoolExecutor executor;
    private volatile Thread lastCreatedThread;

    public ScheduledExecutorScheduler2() {
        this(null, false);
    }

    public ScheduledExecutorScheduler2(String param1, boolean param2) {
        this(param1, param2, null);
    }

    public ScheduledExecutorScheduler2(String param1, boolean param2, ClassLoader param3) {
        this(param1, param2, param3, null);
    }

    public ScheduledExecutorScheduler2(String param1, boolean param2, ClassLoader param3, ThreadGroup param4) {
        this(param1, param2, param3, param4, -1);
    }

    public ScheduledExecutorScheduler2(@Name(value="name") String param1, @Name(value="daemon") boolean param2, @Name(value="classLoader") ClassLoader param3, @Name(value="threadGroup") ThreadGroup param4, @Name(value="threads") int param5) {
        this.name = StringCache.isAscii(param1) ? "Scheduler-" + this.hashCode() : param1;
        this.daemon = param2;
        this.classLoader = param3 == null ? Thread.currentThread().getContextClassLoader() : param3;
        this.threadGroup = param4;
        this.threads = param5;
    }

    @Override
    public void doStart() throws Exception {
        int v1 = this.threads > 0 ? this.threads : 1;
        this.executor = new ScheduledThreadPoolExecutor(v1, param1 -> {
            Thread v2 = this.lastCreatedThread = new Thread(this.threadGroup, param1, this.name + "-" + this.threadCount.incrementAndGet());
            v2.setDaemon(this.daemon);
            v2.setContextClassLoader(this.classLoader);
            return v2;
        });
        this.executor.setRemoveOnCancelPolicy(true);
        super.doStart();
    }

    @Override
    public void doStop22() throws Exception {
        this.executor.shutdownNow();
        super.doStop22();
        this.executor = null;
    }

    @Override
    public ScheduledTaskExecutor.ScheduledTask schedule(Runnable param1, long param2, TimeUnit param4) {
        ScheduledThreadPoolExecutor v5 = this.executor;
        if (v5 == null) {
            return () -> false;
        }
        ScheduledFuture<?> v6 = v5.schedule(param1, param2, param4);
        return new ScheduledCancellable(v6);
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        Thread v3 = this.lastCreatedThread;
        if (v3 == null) {
            Dumpable.dumpObject(param1, this);
            return;
        }
        Dumpable.dump(param1, param2, this, v3.getStackTrace());
    }

    private static class ScheduledCancellable
    implements ScheduledTaskExecutor.ScheduledTask {
        private final ScheduledFuture<?> future;

        public ScheduledCancellable(ScheduledFuture<?> param1) {
            this.future = param1;
        }

        @Override
        public boolean cancel() {
            return this.future.cancel(false);
        }
    }
}

