package com.preemptive.dasho;

import com.preemptive.dasho.AbstractElement;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.HttpUriRequest;

public interface ResourceUriResolver {
    public boolean isRedirected(HttpResponse3 var1, HttpResponse var2, HttpContext var3) throws AbstractElement;

    public HttpUriRequest createRedirectRequest(HttpResponse3 var1, HttpResponse var2, HttpContext var3) throws AbstractElement;
}

