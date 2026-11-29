package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.io.ResourceHandleStub;

public interface HttpResponse
extends ResourceArchive {
    public HttpRequestLine getStatusLine();

    public ResourceHandleStub getEntity();

    public void setEntity(ResourceHandleStub var1);
}
