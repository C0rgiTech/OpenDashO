package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpEndpoint;
import com.preemptive.dasho.HttpEntityEnclosingRequest;
import com.preemptive.dasho.HttpRequestRetryHandler;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.HttpUriRequest;
import com.preemptive.dasho.RequestConfig;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import javax.net.ssl.SSLException;

public class DefaultRetryPolicy
implements HttpRequestRetryHandler {
    public static final DefaultRetryPolicy INSTANCE = new DefaultRetryPolicy();
    private final int maxRetries;
    private final boolean retryOnTimeout;
    private final Set<Class<? extends IOException>> nonRetryableExceptions;

    public DefaultRetryPolicy(int param1, boolean param2, Collection<Class<? extends IOException>> param3) {
        this.maxRetries = param1;
        this.retryOnTimeout = param2;
        this.nonRetryableExceptions = new HashSet<Class<? extends IOException>>();
        this.nonRetryableExceptions.addAll(param3);
    }

    public DefaultRetryPolicy(int param1, boolean param2) {
        this(param1, param2, Arrays.asList(InterruptedIOException.class, UnknownHostException.class, ConnectException.class, NoRouteToHostException.class, SSLException.class));
    }

    public DefaultRetryPolicy() {
        this(3, false);
    }

    @Override
    public boolean retryRequest(IOException param1, int param2, HttpContext param3) {
        Object v52;
        ArgumentAssertions.checkNotNull(param1, "Exception parameter");
        ArgumentAssertions.checkNotNull(param3, "HTTP context");
        if (param2 > this.maxRetries) {
            return false;
        }
        if (this.nonRetryableExceptions.contains(param1.getClass())) {
            return false;
        }
        for (Object v53 : this.nonRetryableExceptions) {
            if (!((Class)v53).isInstance(param1)) continue;
            return false;
        }
        RequestConfig v4 = RequestConfig.adapt(param3);
        v52 = v4.getRequest();
        if (this.isRecoverable((HttpResponse3)v52)) {
            return false;
        }
        if (this.canRetryContent((HttpResponse3)v52)) {
            return true;
        }
        if (!v4.isRequestSent()) return true;
        if (!this.retryOnTimeout) return false;
        return true;
    }

    public boolean canRetryContent(HttpResponse3 param1) {
        if (param1 instanceof HttpEntityEnclosingRequest) return false;
        return true;
    }

    @Deprecated
    public boolean isRecoverable(HttpResponse3 param1) {
        HttpResponse3 v2 = param1;
        if (param1 instanceof HttpEndpoint) {
            v2 = ((HttpEndpoint)param1).getTransport();
        }
        return v2 instanceof HttpUriRequest && ((HttpUriRequest)v2).isAborted();
    }
}

