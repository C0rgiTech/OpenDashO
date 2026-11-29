package com.preemptive.dasho.support.validation;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.http.AttributeValue;
import com.preemptive.dasho.support.io.DecodingInputStream;
import com.preemptive.dasho.support.http.EntityWrapper;
import com.preemptive.dasho.support.io.InputStreamDecorator;
import com.preemptive.dasho.support.io.ResourceHandleStub;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class ChecksummedEntity
extends EntityWrapper {
    private final InputStreamDecorator checksum;
    private InputStream contentStream;

    public ChecksummedEntity(ResourceHandleStub param1, InputStreamDecorator param2) {
        super(param1);
        this.checksum = param2;
    }

    private final InputStream createStream() throws IOException {
        InputStream v1 = this.delegate.getContent();
        return new DecodingInputStream(v1, this.checksum);
    }

    @Override
    public InputStream getContent() throws IOException {
        if (this.delegate.isStreaming()) {
            if (this.contentStream == null) {
                this.contentStream = this.createStream();
            }
        } else {
            return this.createStream();
        }
        return this.contentStream;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void writeTo(OutputStream param1) throws IOException {
        Throwable v52x;
        InputStream v2;
        block3: {
            ArgumentAssertions.checkNotNull(param1, "Output stream");
            v2 = this.getContent();
            try {
                int v4;
                byte[] v3 = new byte[2048];
                while ((v4 = v2.read(v3)) != -1) {
                    param1.write(v3, 0, v4);
                }
            }
            catch (Throwable v52) {
                v52x = v52;
                break block3;
            }
            v2.close();
            return;
        }
        v2.close();
        if (v52x instanceof IOException) {
            throw (IOException)v52x;
        }
        if (v52x instanceof RuntimeException) {
            throw (RuntimeException)v52x;
        }
        if (v52x instanceof Error) {
            throw (Error)v52x;
        }
        throw new IOException(v52x);
    }

    @Override
    public AttributeValue getContentEncoding() {
        return null;
    }

    @Override
    public long getContentLength() {
        return -1L;
    }
}
