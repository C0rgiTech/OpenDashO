package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.http.AttributeValue;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public interface ResourceHandleStub {
    public boolean isRepeatable();

    public boolean isContainer();

    public long getContentLength();

    public AttributeValue getContentType();

    public AttributeValue getContentEncoding();

    public InputStream getContent() throws IOException, UnsupportedOperationException;

    public void writeTo(OutputStream var1) throws IOException;

    public boolean isStreaming();
}
