package com.preemptive.dasho.support.concurrent;

public interface ShutdownRegistry {
    public void runShutdownHooks();

    public static interface ShutdownTask {
        public Runnable getHook();
    }
}
