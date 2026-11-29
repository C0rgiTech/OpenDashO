package com.preemptive.dasho;

import com.preemptive.dasho.BoundsCounter;
import com.preemptive.dasho.DefaultHttpResponseFactory;
import com.preemptive.dasho.ElementBuilder;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.HttpRequestLine;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.MessageConstraints;
import com.preemptive.dasho.NoHttpResponseException;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ScanRuntimeException;
import com.preemptive.dasho.SessionInputBuffer;
import com.preemptive.dasho.SessionInputParser;
import com.preemptive.dasho.TextFragmentParser;
import java.io.IOException;

public class RequestRetryStrategy
extends SessionInputParser<HttpResponse> {
    private final ElementBuilder retryCount;
    private final GrowableCharBuffer connectionConfig;

    public RequestRetryStrategy(SessionInputBuffer param1, TextFragmentParser param2, ElementBuilder param3, MessageConstraints param4) {
        super(param1, param2, param4);
        this.retryCount = param3 != null ? param3 : DefaultHttpResponseFactory.INSTANCE;
        this.connectionConfig = new GrowableCharBuffer(128);
    }

    public HttpResponse retryRequestBridge(SessionInputBuffer param1) throws IOException, ParseException, ScanRuntimeException {
        this.connectionConfig.clear();
        int v2 = param1.readLine(this.connectionConfig);
        if (v2 == -1) {
            throw new NoHttpResponseException("The target server failed to respond");
        }
        BoundsCounter v3 = new BoundsCounter(0, this.connectionConfig.length());
        HttpRequestLine v4 = this.endPoint.parseRequestLine(this.connectionConfig, v3);
        return this.retryCount.newHttpResponse(v4, null);
    }
}

