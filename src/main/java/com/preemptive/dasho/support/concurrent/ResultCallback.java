package com.preemptive.dasho.support.concurrent;

public interface ResultCallback<T> {
    public void onResult(T var1);

    public void onError(Exception var1);

    public void onComplete();
}
