package com.preemptive.dasho;

import com.preemptive.dasho.AbstractHttpMessage;
import com.preemptive.dasho.BasicRequestLine;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.HttpStatusLine;
import com.preemptive.dasho.HttpUriRequest;
import com.preemptive.dasho.ProtocolVersion;
import com.preemptive.dasho.ProtocolVersionResolver;
import java.net.URI;

@Deprecated
public class HttpEndpoint
extends AbstractHttpMessage
implements HttpUriRequest {
    private HttpResponse3 transport;
    private URI uri;
    private String name;
    private ProtocolVersion client;

    public String getName() {
        return this.name;
    }

    @Override
    public ProtocolVersion getProtocolVersion() {
        if (this.client == null) {
            this.client = ProtocolVersionResolver.getProtocolVersion(this.getParams());
        }
        return this.client;
    }

    @Override
    public URI getUri() {
        return this.uri;
    }

    @Override
    public HttpStatusLine getRequestLine() {
        ProtocolVersion v1 = this.getProtocolVersion();
        String v2 = null;
        if (this.uri != null) {
            v2 = this.uri.toASCIIString();
        }
        if (v2 != null && !v2.isEmpty()) {
            return new BasicRequestLine(this.getName(), v2, v1);
        }
        v2 = "/";
        return new BasicRequestLine(this.getName(), v2, v1);
    }

    @Override
    public boolean isAborted() {
        return false;
    }

    public HttpResponse3 getTransport() {
        return this.transport;
    }
}

