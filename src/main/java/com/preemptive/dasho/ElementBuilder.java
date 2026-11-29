package com.preemptive.dasho;

import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpRequestLine;
import com.preemptive.dasho.HttpResponse;

public interface ElementBuilder {
    public HttpResponse newHttpResponse(HttpRequestLine var1, HttpContext var2);
}

