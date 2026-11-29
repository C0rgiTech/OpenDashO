package com.preemptive.dasho;

import com.preemptive.dasho.AbstractHttpRequest;
import java.net.URI;

public class HttpGetRequest
extends AbstractHttpRequest {
    private boolean aborted;

    public HttpGetRequest() {
    }

    public HttpGetRequest(URI param1) {
        this.setUri(param1);
    }

    @Override
    public String getMethod() {
        return "GET";
    }

    @Override
    public boolean isAborted() {
        return this.aborted;
    }

}

