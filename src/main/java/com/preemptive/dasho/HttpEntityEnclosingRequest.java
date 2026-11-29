package com.preemptive.dasho;

import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.ResourceHandleStub;

public interface HttpEntityEnclosingRequest
extends HttpResponse3 {
    public boolean expectContinue();

    public void setEntity(ResourceHandleStub var1);

    public ResourceHandleStub getEntity();
}

