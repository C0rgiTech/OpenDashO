package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.io.ResourceHandleStub;
import java.io.IOException;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public class HttpResponseProxy
implements CloseableHttpResponse {
    private final HttpResponse originalResponse;
    private final HttpExchangeWrapper entityDetails;

    public HttpResponseProxy(HttpResponse param1, HttpExchangeWrapper param2) {
        this.originalResponse = param1;
        this.entityDetails = param2;
        ResponseEntityProxy.wrap(param1, param2);
    }

    @Override
    public void close() throws IOException {
        if (this.entityDetails != null) {
            this.entityDetails.close();
        }
    }

    @Override
    public HttpRequestLine getStatusLine() {
        return this.originalResponse.getStatusLine();
    }

    @Override
    public ResourceHandleStub getEntity() {
        return this.originalResponse.getEntity();
    }

    @Override
    public void setEntity(ResourceHandleStub param1) {
        this.originalResponse.setEntity(param1);
    }

    @Override
    public ProtocolVersion getProtocolVersion() {
        return this.originalResponse.getProtocolVersion();
    }

    @Override
    public boolean containsHeader(String param1) {
        return ((AbstractHttpMessage)this.originalResponse).containsHeader(param1);
    }

    @Override
    public AttributeValue[] getHeaders(String param1) {
        return this.originalResponse.getHeaders(param1);
    }

    @Override
    public AttributeValue getFirstHeader(String param1) {
        return this.originalResponse.getFirstHeader(param1);
    }

    @Override
    public AttributeValue[] getAllHeaders() {
        return this.originalResponse.getAllHeaders();
    }

    @Override
    public void addHeader(AttributeValue param1) {
        this.originalResponse.addHeader(param1);
    }

    @Override
    public void setAttribute(String param1, String param2) {
        this.originalResponse.setAttribute(param1, param2);
    }

    @Override
    public void addAttribute(String param1, String param2) {
        this.originalResponse.addAttribute(param1, param2);
    }

    @Override
    public void setHeaders(AttributeValue[] param1) {
        this.originalResponse.setHeaders(param1);
    }

    @Override
    public void removeHeaders(String param1) {
        this.originalResponse.removeHeaders(param1);
    }

    @Override
    public AttributeIterator getProtocolVersionByName(String param1) {
        return this.originalResponse.getProtocolVersionByName(param1);
    }

    @Override
    public PropertyStore getParams() {
        return this.originalResponse.getParams();
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder("HttpResponseProxy{");
        v1.append(this.originalResponse);
        v1.append('}');
        return v1.toString();
    }
}
