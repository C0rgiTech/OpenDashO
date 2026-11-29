package com.preemptive.dasho.support.http;

import com.preemptive.dasho.bytecode.model.AbstractElement;

public interface ResourceUriResolver {
    public boolean isRedirected(HttpResponse3 var1, HttpResponse var2, HttpContext var3) throws AbstractElement;

    public HttpUriRequest createRedirectRequest(HttpResponse3 var1, HttpResponse var2, HttpContext var3) throws AbstractElement;
}
