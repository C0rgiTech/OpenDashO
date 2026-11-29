package com.preemptive.dasho.engine;

public interface TaskStatus {
    public String getName();

    public void markConfigured();

    public void clearConfigured();

    public boolean isConfigured();

    public boolean isCancelled();
}
