package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.http.auth.NtlmScheme;

public class SessionFactory
implements UrlHandler,
HttpConnectionFactory {
    @Override
    public HttpClientConnection2 create(HttpContext param1) {
        return new NtlmScheme();
    }
}
