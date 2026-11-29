package com.preemptive.dasho;

import com.preemptive.dasho.AbstractHttpMessage;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.BasicRequestLine;
import com.preemptive.dasho.HttpProtocolVersion;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.HttpStatusLine;
import com.preemptive.dasho.ProtocolVersion;

public class BasicHttpRequest
extends AbstractHttpMessage
implements HttpResponse3 {
   @Override
   public ProtocolVersion getProtocolVersion() {
      return this.requestLine.getProtocolVersion();
   }

    private final String method;
    private final String uri;
    private HttpStatusLine requestLine;

    public BasicHttpRequest(String param1, String param2, ProtocolVersion param3) {
        this(new BasicRequestLine(param1, param2, param3));
    }

    public BasicHttpRequest(HttpStatusLine param1) {
        this.requestLine = ArgumentAssertions.checkNotNull(param1, "Request line");
        this.method = param1.getStatusLine();
        this.uri = param1.getReasonPhrase();
    }

    @Override
    public HttpStatusLine getRequestLine() {
        if (this.requestLine == null) {
            this.requestLine = new BasicRequestLine(this.method, this.uri, HttpProtocolVersion.HTTP_1_1);
        }
        return this.requestLine;
    }

    public String toString() {
        return this.method + ' ' + this.uri + ' ' + this.headerGroup;
    }
}

