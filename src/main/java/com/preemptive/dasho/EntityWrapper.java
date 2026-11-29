package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.ResourceHandleStub;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class EntityWrapper
implements ResourceHandleStub {
    public ResourceHandleStub delegate;

    public EntityWrapper(ResourceHandleStub param1) {
        this.delegate = ArgumentAssertions.checkNotNull(param1, "Wrapped entity");
    }

    @Override
    public boolean isRepeatable() {
        return this.delegate.isRepeatable();
    }

    @Override
    public boolean isContainer() {
        return this.delegate.isContainer();
    }

    @Override
    public long getContentLength() {
        return this.delegate.getContentLength();
    }

    @Override
    public AttributeValue getContentType() {
        return this.delegate.getContentType();
    }

    @Override
    public AttributeValue getContentEncoding() {
        return this.delegate.getContentEncoding();
    }

    @Override
    public InputStream getContent() throws IOException {
        return this.delegate.getContent();
    }

    @Override
    public void writeTo(OutputStream param1) throws IOException {
        this.delegate.writeTo(param1);
    }

    @Override
    public boolean isStreaming() {
        return this.delegate.isStreaming();
    }
}

