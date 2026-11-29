package com.preemptive.dasho;

import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.BasicHeader;
import com.preemptive.dasho.ResourceHandleStub;

public abstract class AbstractHttpEntity
implements ResourceHandleStub {
    public AttributeValue contentType;
    public AttributeValue contentEncoding;
    public boolean chunked;

    @Override
    public AttributeValue getContentType() {
        return this.contentType;
    }

    @Override
    public AttributeValue getContentEncoding() {
        return this.contentEncoding;
    }

    @Override
    public boolean isContainer() {
        return this.chunked;
    }

    public void setContentType(AttributeValue param1) {
        this.contentType = param1;
    }

    public void setContentTypeHeader(String param1) {
        BasicHeader v2 = null;
        if (param1 != null) {
            v2 = new BasicHeader("Content-Type", param1);
        }
        this.setContentType(v2);
    }

    public void setContentEncoding(AttributeValue param1) {
        this.contentEncoding = param1;
    }

    public void setChunked(boolean param1) {
        this.chunked = param1;
    }

    public String toString() {
        long v2;
        StringBuilder v1 = new StringBuilder();
        v1.append('[');
        if (this.contentType != null) {
            v1.append("Content-Type: ");
            v1.append(this.contentType.getValue());
            v1.append(',');
        }
        if (this.contentEncoding != null) {
            v1.append("Content-Encoding: ");
            v1.append(this.contentEncoding.getValue());
            v1.append(',');
        }
        if ((v2 = this.getContentLength()) >= 0L) {
            v1.append("Content-Length: ");
            v1.append(v2);
            v1.append(',');
        }
        v1.append("Chunked: ");
        v1.append(this.chunked);
        v1.append(']');
        return v1.toString();
    }
}

