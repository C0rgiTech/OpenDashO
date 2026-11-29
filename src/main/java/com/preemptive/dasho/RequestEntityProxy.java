package com.preemptive.dasho;

import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.HttpEntityEnclosingRequest;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.ResourceHandleStub;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class RequestEntityProxy
implements ResourceHandleStub {
    private final ResourceHandleStub entity;
    private boolean consumed = false;

    public static void enhance(HttpEntityEnclosingRequest param0) {
        ResourceHandleStub v1 = param0.getEntity();
        if (v1 != null && !v1.isRepeatable() && !RequestEntityProxy.isEnhanced(v1)) {
            param0.setEntity(new RequestEntityProxy(v1));
        }
    }

    public static boolean isEnhanced(ResourceHandleStub param0) {
        return param0 instanceof RequestEntityProxy;
    }

    public static boolean isEnhanced(HttpResponse3 param0) {
        ResourceHandleStub v1;
        if (param0 instanceof HttpEntityEnclosingRequest && (v1 = ((HttpEntityEnclosingRequest)param0).getEntity()) != null) {
            RequestEntityProxy v2;
            if (RequestEntityProxy.isEnhanced(v1) && !(v2 = (RequestEntityProxy)v1).isConsumed()) {
                return true;
            }
            return v1.isRepeatable();
        }
        return true;
    }

    public RequestEntityProxy(ResourceHandleStub param1) {
        this.entity = param1;
    }

    public boolean isConsumed() {
        return this.consumed;
    }

    @Override
    public boolean isRepeatable() {
        return this.entity.isRepeatable();
    }

    @Override
    public boolean isContainer() {
        return this.entity.isContainer();
    }

    @Override
    public long getContentLength() {
        return this.entity.getContentLength();
    }

    @Override
    public AttributeValue getContentType() {
        return this.entity.getContentType();
    }

    @Override
    public AttributeValue getContentEncoding() {
        return this.entity.getContentEncoding();
    }

    @Override
    public InputStream getContent() throws IOException, IllegalStateException {
        return this.entity.getContent();
    }

    @Override
    public void writeTo(OutputStream param1) throws IOException {
        this.consumed = true;
        this.entity.writeTo(param1);
    }

    @Override
    public boolean isStreaming() {
        return this.entity.isStreaming();
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder("RequestEntityProxy{");
        v1.append(this.entity);
        v1.append('}');
        return v1.toString();
    }
}

