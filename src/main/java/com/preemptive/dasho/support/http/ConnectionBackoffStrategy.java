package com.preemptive.dasho.support.http;


public interface ConnectionBackoffStrategy {
    public boolean shouldBackoffOnException(Throwable var1);

    public boolean shouldBackoff(HttpResponse var1);
}
