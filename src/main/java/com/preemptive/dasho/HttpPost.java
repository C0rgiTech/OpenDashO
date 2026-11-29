package com.preemptive.dasho;

import com.preemptive.dasho.EntityEnclosingRequest;
import java.net.URI;

public class HttpPost
extends EntityEnclosingRequest {
    public HttpPost() {
    }

    public HttpPost(String param1) {
        this.setUri(URI.create(param1));
    }

    @Override
    public String getMethod() {
        return "POST";
    }

    public boolean isAborted() {
        return false;
    }
}
