package com.preemptive.dasho.support.http.auth;

import com.preemptive.dasho.support.http.HttpClientConnection2;
import com.preemptive.dasho.support.http.HttpConnectionFactory;
import com.preemptive.dasho.support.http.HttpContext;
import com.preemptive.dasho.support.http.UrlHandler;
import java.nio.charset.Charset;

public class BasicSchemeFactory
implements UrlHandler,
HttpConnectionFactory {
    private final Charset charset;

    public BasicSchemeFactory(Charset param1) {
        this.charset = param1;
    }

    public BasicSchemeFactory() {
        this(null);
    }

    @Override
    public HttpClientConnection2 create(HttpContext param1) {
        return new BasicAuthScheme(this.charset);
    }
}
