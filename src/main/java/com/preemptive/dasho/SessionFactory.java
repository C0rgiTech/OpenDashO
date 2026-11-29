package com.preemptive.dasho;

import com.preemptive.dasho.HttpClientConnection2;
import com.preemptive.dasho.HttpConnectionFactory;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.NtlmScheme;
import com.preemptive.dasho.UrlHandler;

public class SessionFactory
implements UrlHandler,
HttpConnectionFactory {
    @Override
    public HttpClientConnection2 create(HttpContext param1) {
        return new NtlmScheme();
    }
}

