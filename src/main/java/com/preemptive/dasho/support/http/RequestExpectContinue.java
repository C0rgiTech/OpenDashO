package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.logging.ParseException;
import com.preemptive.dasho.support.io.ResourceHandleStub;
import java.io.IOException;

public class RequestExpectContinue
implements ChannelVisitor {
    @Override
    public void process(HttpResponse3 param1, HttpContext param2) throws ParseException, IOException {
        ArgumentAssertions.checkNotNull(param1, "HTTP request");
        if (!param1.containsHeader("Expect") && param1 instanceof HttpEntityEnclosingRequest) {
            RequestConfig v5;
            HttpRequestConfig v6;
            ProtocolVersion v3 = param1.getRequestLine().getProtocolVersion();
            ResourceHandleStub v4 = ((HttpEntityEnclosingRequest)param1).getEntity();
            if (v4 != null && v4.getContentLength() != 0L && !v3.isCompatibleWith(HttpProtocolVersion.HTTP_1_0) && (v6 = (v5 = RequestConfig.adapt(param2)).getUserToken()).isExpectContinueEnabled()) {
                param1.setAttribute("Expect", "100-continue");
            }
        }
    }
}
