package com.preemptive.dasho;

import com.preemptive.dasho.HttpRequestLine;
import com.preemptive.dasho.ResourceArchive;
import com.preemptive.dasho.ResourceHandleStub;

public interface HttpResponse
extends ResourceArchive {
    public HttpRequestLine getStatusLine();

    public ResourceHandleStub getEntity();

    public void setEntity(ResourceHandleStub var1);
}

