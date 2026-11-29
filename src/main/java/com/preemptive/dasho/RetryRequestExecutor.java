package com.preemptive.dasho;

import com.preemptive.dasho.AbstractTypeElement;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.DexBuffer;
import com.preemptive.dasho.HttpExecutionAware;
import com.preemptive.dasho.HttpRequestExecutor;
import com.preemptive.dasho.HttpRequestRetryHandler;
import com.preemptive.dasho.HttpRouteImpl;
import com.preemptive.dasho.NoHttpResponseException;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ProgressEventListener;
import com.preemptive.dasho.RequestConfig;
import com.preemptive.dasho.RequestEntityProxy;
import com.preemptive.dasho.RequestWrapper;
import com.preemptive.dasho.TypeResolverRegistry;
import java.io.IOException;

public class RetryRequestExecutor
implements HttpRequestExecutor {
    private final ProgressEventListener log = TypeResolverRegistry.getResolver(this.getClass());
    private final HttpRequestExecutor requestExecutor;
    private final HttpRequestRetryHandler retryHandler;

    public RetryRequestExecutor(HttpRequestExecutor param1, HttpRequestRetryHandler param2) {
        ArgumentAssertions.checkNotNull(param1, "HTTP request executor");
        ArgumentAssertions.checkNotNull(param2, "HTTP request retry handler");
        this.requestExecutor = param1;
        this.retryHandler = param2;
    }

    @Override
    public DexBuffer execute(HttpRouteImpl param1, RequestWrapper param2, RequestConfig param3, HttpExecutionAware param4) throws IOException, ParseException {
        IOException v72 = null;
        ArgumentAssertions.checkNotNull(param1, "HTTP route");
        ArgumentAssertions.checkNotNull(param2, "HTTP request");
        ArgumentAssertions.checkNotNull(param3, "HTTP context");
        AttributeValue[] v5 = param2.getAllHeaders();
        int v6 = 1;
        while (true) {
            block7: {
                try {
                    return this.requestExecutor.execute(param1, param2, param3, param4);
                }
                catch (IOException v73) {
                    if (param4 != null && param4.isCommitted()) {
                        this.log.processData("Request has been aborted");
                        throw v73;
                    }
                    if (!this.retryHandler.retryRequest(v73, v6, param3)) break;
                    if (!this.log.isProcessComplete()) break block7;
                    this.log.processComplete("I/O exception (" + v73.getClass().getName() + ") caught when processing request to " + param1 + ": " + v73.getMessage());
                }
            }
            if (this.log.isProcessRunning()) {
                this.log.processFailure(v72.getMessage(), v72);
            }
            if (!RequestEntityProxy.isEnhanced(param2)) {
                this.log.processData("Cannot retry non-repeatable request");
                throw new AbstractTypeElement("Cannot retry request with a non-repeatable request entity", v72);
            }
            param2.setHeaders(v5);
            if (this.log.isProcessComplete()) {
                this.log.processComplete("Retrying request to " + param1);
            }
            ++v6;
        }
        if (!(v72 instanceof NoHttpResponseException)) throw v72;
        NoHttpResponseException v8 = new NoHttpResponseException(param1.getHost().asAuthority() + " failed to respond");
        v8.setStackTrace(v72.getStackTrace());
        throw v8;
    }
}

