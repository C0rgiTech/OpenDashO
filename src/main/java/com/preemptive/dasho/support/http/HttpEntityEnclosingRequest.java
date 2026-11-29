package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.io.ResourceHandleStub;

public interface HttpEntityEnclosingRequest
extends HttpResponse3 {
    public boolean expectContinue();

    public void setEntity(ResourceHandleStub var1);

    public ResourceHandleStub getEntity();
}
