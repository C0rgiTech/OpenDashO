package com.preemptive.dasho;

import com.preemptive.dasho.AbstractHttpRequest;
import java.net.URI;

public class HttpHeadRequest
extends AbstractHttpRequest {
    public HttpHeadRequest() {
    }

    public HttpHeadRequest(URI param1) {
        this.setUri(param1);
    }

    @Override
    public String getMethod() {
        return "HEAD";
    }

    @Override
    public boolean isAborted() {
        return false;
    }
}

