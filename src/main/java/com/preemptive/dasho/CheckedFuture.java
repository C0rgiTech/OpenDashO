package com.preemptive.dasho;

import com.preemptive.dasho.Cancellable;
import com.preemptive.dasho.ClientProtocolException;
import com.preemptive.dasho.HttpMessageExchange;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

public interface CheckedFuture
extends Cancellable {
    public HttpMessageExchange get(long var1, TimeUnit var3) throws InterruptedException, ExecutionException, ClientProtocolException;
}

