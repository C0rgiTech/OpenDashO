package com.preemptive.dasho;

import com.preemptive.dasho.BasicRequestLine;
import com.preemptive.dasho.ConnectionConfigHolder;
import com.preemptive.dasho.HttpRequestConfig;
import com.preemptive.dasho.HttpStatusLine;
import com.preemptive.dasho.HttpUriRequest;
import com.preemptive.dasho.MarkableHttpResponse;
import com.preemptive.dasho.ProtocolVersion;
import com.preemptive.dasho.ProtocolVersionResolver;
import java.net.URI;

public abstract class AbstractHttpRequest
extends MarkableHttpResponse
implements HttpUriRequest,
ConnectionConfigHolder {
    private ProtocolVersion version;
    private URI uri;
    private HttpRequestConfig config;

    public abstract String getMethod();

    public void setVersion(ProtocolVersion param1) {
        this.version = param1;
    }

    @Override
    public ProtocolVersion getProtocolVersion() {
        return this.version != null ? this.version : ProtocolVersionResolver.getProtocolVersion(this.getParams());
    }

    @Override
    public URI getUri() {
        return this.uri;
    }

    @Override
    public HttpStatusLine getRequestLine() {
        String v1 = this.getMethod();
        ProtocolVersion v2 = this.getProtocolVersion();
        URI v3 = this.getUri();
        String v4 = null;
        if (v3 != null) {
            v4 = v3.toASCIIString();
        }
        if (v4 != null && !v4.isEmpty()) {
            return new BasicRequestLine(v1, v4, v2);
        }
        v4 = "/";
        return new BasicRequestLine(v1, v4, v2);
    }

    @Override
    public HttpRequestConfig getConfig() {
        return this.config;
    }

    public void setConfig(HttpRequestConfig param1) {
        this.config = param1;
    }

    public void setUri(URI param1) {
        this.uri = param1;
    }

    public String toString() {
        return this.getMethod() + " " + this.getUri() + " " + this.getProtocolVersion();
    }
}

