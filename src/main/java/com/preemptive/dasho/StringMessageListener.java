package com.preemptive.dasho;

public interface StringMessageListener<T> {
    public void onMessage(T var1);

    default public void postAsync(T param1) {
        new Thread(() -> this.onMessage(param1)).start();
    }
}

