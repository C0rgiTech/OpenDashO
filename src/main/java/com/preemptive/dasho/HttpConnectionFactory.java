package com.preemptive.dasho;

import com.preemptive.dasho.HttpClientConnection2;
import com.preemptive.dasho.HttpContext;

public interface HttpConnectionFactory {
    public HttpClientConnection2 create(HttpContext var1);
}

