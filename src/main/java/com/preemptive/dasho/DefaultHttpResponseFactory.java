package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.BasicHttpResponse;
import com.preemptive.dasho.ElementBuilder;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpRequestLine;
import com.preemptive.dasho.HttpResponse;
import com.preemptive.dasho.HttpStatusTextBundle;
import com.preemptive.dasho.LocalizedMessageResolver;
import java.util.Locale;

public class DefaultHttpResponseFactory
implements ElementBuilder {
    public static final DefaultHttpResponseFactory INSTANCE = new DefaultHttpResponseFactory();
    public final LocalizedMessageResolver reasonCatalog;

    public DefaultHttpResponseFactory(LocalizedMessageResolver param1) {
        this.reasonCatalog = ArgumentAssertions.checkNotNull(param1, "Reason phrase catalog");
    }

    public DefaultHttpResponseFactory() {
        this(HttpStatusTextBundle.INSTANCE);
    }

    @Override
    public HttpResponse newHttpResponse(HttpRequestLine param1, HttpContext param2) {
        ArgumentAssertions.checkNotNull(param1, "Status line");
        return new BasicHttpResponse(param1, this.reasonCatalog, this.getLocale(param2));
    }

    public Locale getLocale(HttpContext param1) {
        return Locale.getDefault();
    }
}

