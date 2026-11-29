package com.preemptive.dasho;

import com.preemptive.dasho.AbstractHttpMessage;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.BasicRequestLine;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpEntityEnclosingRequest;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.HttpStatusLine;
import com.preemptive.dasho.HttpUriRequest;
import com.preemptive.dasho.PropertyStore;
import com.preemptive.dasho.ProtocolVersion;
import com.preemptive.dasho.ResourceHandleStub;
import java.net.URI;

public class RequestWrapper
extends AbstractHttpMessage
implements HttpUriRequest {
    private final HttpResponse3 request;
    private final HostPort2 route;
    private final String method;
    private HttpStatusLine requestLine;
    private ProtocolVersion protocolVersion;
    private URI uri;

    private RequestWrapper(HttpResponse3 param1, HostPort2 param2) {
        this.request = ArgumentAssertions.checkNotNull(param1, "HTTP request");
        this.route = param2;
        this.protocolVersion = this.request.getRequestLine().getProtocolVersion();
        this.method = this.request.getRequestLine().getStatusLine();
        this.uri = param1 instanceof HttpUriRequest ? ((HttpUriRequest)param1).getUri() : null;
        this.setHeaders(param1.getAllHeaders());
    }

    @Override
    public ProtocolVersion getProtocolVersion() {
        ProtocolVersion protocolVersion;
        if (this.protocolVersion != null) {
            protocolVersion = this.protocolVersion;
            return protocolVersion;
        }
        protocolVersion = this.request.getProtocolVersion();
        return protocolVersion;
    }

    @Override
    public URI getUri() {
        return this.uri;
    }

    public void setUri(URI param1) {
        this.uri = param1;
        this.requestLine = null;
    }

    @Override
    public boolean isAborted() {
        return false;
    }

    @Override
    public HttpStatusLine getRequestLine() {
        if (this.requestLine != null) return this.requestLine;
        String v1 = this.uri != null ? this.uri.toASCIIString() : this.request.getRequestLine().getReasonPhrase();
        if (v1 == null || v1.isEmpty()) {
            v1 = "/";
        }
        this.requestLine = new BasicRequestLine(this.method, v1, this.getProtocolVersion());
        return this.requestLine;
    }

    public HttpResponse3 getRequest() {
        return this.request;
    }

    public HostPort2 getRoute() {
        return this.route;
    }

    public String toString() {
        return this.getRequestLine() + " " + this.headerGroup;
    }

    public static RequestWrapper wrap(HttpResponse3 param0) {
        return RequestWrapper.wrap(param0, null);
    }

    public static RequestWrapper wrap(HttpResponse3 param0, HostPort2 param1) {
        RequestWrapper requestWrapper;
        ArgumentAssertions.checkNotNull(param0, "HTTP request");
        if (param0 instanceof HttpEntityEnclosingRequest) {
            requestWrapper = new EntityEnclosingRequestWrapper((HttpEntityEnclosingRequest)param0, param1);
            return requestWrapper;
        }
        requestWrapper = new RequestWrapper(param0, param1);
        return requestWrapper;
    }

    @Override
    @Deprecated
   public PropertyStore getParams() {
      if (this.params == null) {
         this.params = this.request.getParams().copy();
      }

      return this.params;
   }

    public static class Anonymous1 {
    }

    public static class EntityEnclosingRequestWrapper
    extends RequestWrapper
    implements HttpEntityEnclosingRequest {
        private ResourceHandleStub entity;

        public EntityEnclosingRequestWrapper(HttpEntityEnclosingRequest param1, HostPort2 param2) {
            super(param1, param2);
            this.entity = param1.getEntity();
        }

        @Override
        public ResourceHandleStub getEntity() {
            return this.entity;
        }

        @Override
        public void setEntity(ResourceHandleStub param1) {
            this.entity = param1;
        }

        @Override
        public boolean expectContinue() {
            AttributeValue v1 = this.getFirstHeader("Expect");
            if (v1 == null) return false;
            if (!"100-continue".equalsIgnoreCase(v1.getValue())) return false;
            return true;
        }
    }
}

