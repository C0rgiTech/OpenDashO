package com.preemptive.dasho;

import com.preemptive.dasho.DigestScheme;
import com.preemptive.dasho.HttpClientConnection2;
import com.preemptive.dasho.HttpConnectionFactory;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.UrlHandler;
import java.nio.charset.Charset;

public class DigestSchemeFactory
implements UrlHandler,
HttpConnectionFactory {
    private final Charset charset;

    public DigestSchemeFactory(Charset param1) {
        this.charset = param1;
    }

    public DigestSchemeFactory() {
        this(null);
    }

    @Override
    public HttpClientConnection2 create(HttpContext param1) {
        return new DigestScheme(this.charset);
    }
}

