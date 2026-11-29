package com.preemptive.dasho.support.http;


public interface ServiceUnavailableRetryStrategy {
    public boolean retryRequest(HttpResponse var1, int var2, HttpContext var3);

    public long getRetryInterval();
}
