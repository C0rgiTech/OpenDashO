package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ClientConnectionManager;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

public final class IdleConnectionEvictor {
    private final ClientConnectionManager connectionManager;
    private final ThreadFactory threadFactory;
    private final Thread evictorThread;
    private final long sleepTime;
    private final long maxIdleTime;
    private volatile Exception exception;

    public IdleConnectionEvictor(final ClientConnectionManager param1, ThreadFactory param2, long param3, TimeUnit param5, long param6, TimeUnit param8) {
        this.connectionManager = ArgumentAssertions.checkNotNull(param1, "Connection manager");
        this.threadFactory = param2 != null ? param2 : new EvictorThreadFactory();
        this.sleepTime = param5 != null ? param5.toMillis(param3) : param3;
        this.maxIdleTime = param8 != null ? param8.toMillis(param6) : param6;
        this.evictorThread = this.threadFactory.newThread(new Runnable(){

            @Override
            public void run() {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        Thread.sleep(IdleConnectionEvictor.this.sleepTime);
                        param1.closeExpiredConnections();
                        if (IdleConnectionEvictor.this.maxIdleTime <= 0L) continue;
                        param1.closeIdleConnections(IdleConnectionEvictor.this.maxIdleTime, TimeUnit.MILLISECONDS);
                    }
                    return;
                }
                catch (Exception v1) {
                    IdleConnectionEvictor.captureException(IdleConnectionEvictor.this, v1);
                    return;
                }
            }
        });
    }

    public IdleConnectionEvictor(ClientConnectionManager param1, long param2, TimeUnit param4, long param5, TimeUnit param7) {
        this(param1, null, param2, param4, param5, param7);
    }

    public void start() {
        this.evictorThread.start();
    }

    public void shutdown() {
        this.evictorThread.interrupt();
    }

    public void evictIdleConnections(long param1, TimeUnit param3) throws InterruptedException {
        this.evictorThread.join((param3 != null ? param3 : TimeUnit.MILLISECONDS).toMillis(param1));
    }

    public static /* synthetic */ Exception captureException(IdleConnectionEvictor param0, Exception param1) {
        param0.exception = param1;
        return param1;
    }

    public static class EvictorThreadFactory
    implements ThreadFactory {
        @Override
        public Thread newThread(Runnable param1) {
            Thread v2 = new Thread(param1, "Connection evictor");
            v2.setDaemon(true);
            return v2;
        }
    }
}

