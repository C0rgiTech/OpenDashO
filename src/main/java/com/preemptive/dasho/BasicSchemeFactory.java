package com.preemptive.dasho;

import com.preemptive.dasho.BasicAuthScheme;
import com.preemptive.dasho.HttpClientConnection2;
import com.preemptive.dasho.HttpConnectionFactory;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.UrlHandler;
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

