package com.preemptive.dasho.support.logging;

public interface StringMessageListener<T> {
    public void onMessage(T var1);

    default public void postAsync(T param1) {
        new Thread(() -> this.onMessage(param1)).start();
    }
}
