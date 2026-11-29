package com.preemptive.dasho.support.concurrent;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.http.BackoffManager;
import com.preemptive.dasho.support.http.ConnectionBackoffStrategy;
import com.preemptive.dasho.support.http.CloseableHttpResponse;
import com.preemptive.dasho.support.http.HttpExecutionAware;
import com.preemptive.dasho.support.http.HttpRequestExecutor;
import com.preemptive.dasho.support.http.HttpResponse;
import com.preemptive.dasho.support.http.HttpRouteImpl;
import com.preemptive.dasho.support.logging.ParseException;
import com.preemptive.dasho.support.http.RequestConfig;
import com.preemptive.dasho.support.http.RequestWrapper;
import java.io.Closeable;
import java.io.IOException;
import java.lang.reflect.UndeclaredThrowableException;

public class BackoffRequestExecutor
implements HttpRequestExecutor {
    private final HttpRequestExecutor requestExecutor;
    private final ConnectionBackoffStrategy backoffStrategy;
    private final BackoffManager backoffManager;

    public BackoffRequestExecutor(HttpRequestExecutor param1, ConnectionBackoffStrategy param2, BackoffManager param3) {
        ArgumentAssertions.checkNotNull(param1, "HTTP client request executor");
        ArgumentAssertions.checkNotNull(param2, "Connection backoff strategy");
        ArgumentAssertions.checkNotNull(param3, "Backoff manager");
        this.requestExecutor = param1;
        this.backoffStrategy = param2;
        this.backoffManager = param3;
    }

    @Override
    public CloseableHttpResponse execute(HttpRouteImpl param1, RequestWrapper param2, RequestConfig param3, HttpExecutionAware param4) throws IOException, ParseException {
        ArgumentAssertions.checkNotNull(param1, "HTTP route");
        ArgumentAssertions.checkNotNull(param2, "HTTP request");
        ArgumentAssertions.checkNotNull(param3, "HTTP context");
        CloseableHttpResponse v5;
        try {
            v5 = this.requestExecutor.execute(param1, param2, param3, param4);
        }
        catch (Exception v62) {
            if (this.backoffStrategy.shouldBackoffOnException(v62)) {
                this.backoffManager.backOff(param1);
            }
            if (v62 instanceof RuntimeException) {
                throw (RuntimeException)v62;
            }
            if (v62 instanceof ParseException) {
                throw (ParseException)v62;
            }
            if (!(v62 instanceof IOException)) {
                throw new UndeclaredThrowableException(v62);
            }
            throw (IOException)v62;
        }
        if (this.backoffStrategy.shouldBackoff((HttpResponse)((Object)v5))) {
            this.backoffManager.backOff(param1);
            return v5;
        }
        this.backoffManager.upgrade(param1);
        return v5;
    }
}
