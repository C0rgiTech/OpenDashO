package com.preemptive.dasho;

import com.preemptive.dasho.AbstractElement;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ChannelVisitor;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpEntityEnclosingRequest;
import com.preemptive.dasho.HttpProtocolVersion;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.ProtocolVersion;
import com.preemptive.dasho.ResourceHandleStub;
import java.io.IOException;

public class RequestContentInterceptor
implements ChannelVisitor {
    private final boolean httpContext;

    public RequestContentInterceptor() {
        this(false);
    }

    public RequestContentInterceptor(boolean param1) {
        this.httpContext = param1;
    }

    @Override
    public void process(HttpResponse3 param1, HttpContext param2) throws ParseException, IOException {
        ArgumentAssertions.checkNotNull(param1, "HTTP request");
        if (!(param1 instanceof HttpEntityEnclosingRequest)) return;
        if (this.httpContext) {
            param1.removeHeaders("Transfer-Encoding");
            param1.removeHeaders("Content-Length");
        } else {
            if (param1.containsHeader("Transfer-Encoding")) {
                throw new AbstractElement("Transfer-encoding header already present");
            }
            if (param1.containsHeader("Content-Length")) {
                throw new AbstractElement("Content-Length header already present");
            }
        }
        ProtocolVersion v3 = param1.getRequestLine().getProtocolVersion();
        ResourceHandleStub v4 = ((HttpEntityEnclosingRequest)param1).getEntity();
        if (v4 == null) {
            param1.setAttribute("Content-Length", "0");
            return;
        }
        if (!v4.isContainer() && v4.getContentLength() >= 0L) {
            param1.setAttribute("Content-Length", Long.toString(v4.getContentLength()));
        } else {
            if (v3.isCompatibleWith(HttpProtocolVersion.HTTP_1_0)) {
                throw new AbstractElement("Chunked transfer encoding not allowed for " + v3);
            }
            param1.setAttribute("Transfer-Encoding", "chunked");
        }
        if (v4.getContentType() != null && !param1.containsHeader("Content-Type")) {
            param1.addHeader(v4.getContentType());
        }
        if (v4.getContentEncoding() == null) return;
        if (param1.containsHeader("Content-Encoding")) return;
        param1.addHeader(v4.getContentEncoding());
    }
}

