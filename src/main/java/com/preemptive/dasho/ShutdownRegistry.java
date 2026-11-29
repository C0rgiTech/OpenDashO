package com.preemptive.dasho;

public interface ShutdownRegistry {
    public void runShutdownHooks();

    public static interface ShutdownTask {
        public Runnable getHook();
    }
}

