package com.preemptive.dasho.support.concurrent;

import com.preemptive.dasho.support.http.ClientProtocolException;
import com.preemptive.dasho.support.http.HttpMessageExchange;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

public interface CheckedFuture
extends Cancellable {
    public HttpMessageExchange get(long var1, TimeUnit var3) throws InterruptedException, ExecutionException, ClientProtocolException;
}
