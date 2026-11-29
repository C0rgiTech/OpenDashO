package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.ChannelVisitor;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.ParseException;
import java.io.IOException;
import java.util.Collection;

public class DefaultHeadersRequestInterceptor
implements ChannelVisitor {
    private final Collection<? extends AttributeValue> defaultHeaders;

    public DefaultHeadersRequestInterceptor(Collection<? extends AttributeValue> param1) {
        this.defaultHeaders = param1;
    }

    public DefaultHeadersRequestInterceptor() {
        this(null);
    }

    @Override
    public void process(HttpResponse3 param1, HttpContext param2) throws ParseException, IOException {
        ArgumentAssertions.checkNotNull(param1, "HTTP request");
        String v3 = param1.getRequestLine().getStatusLine();
        if (v3.equalsIgnoreCase("CONNECT")) {
            return;
        }
        Collection<? extends AttributeValue> v4 = (Collection<? extends AttributeValue>)param1.getParams().getParameter("http.default-headers");
        if (v4 == null) {
            v4 = this.defaultHeaders;
        }
        if (v4 != null) {
            for (AttributeValue v6 : v4) {
                param1.addHeader(v6);
            }
        }
    }
}

