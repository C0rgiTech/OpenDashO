package com.preemptive.dasho;

import com.preemptive.dasho.AbstractHttpEntity;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.EmptyInputStream;
import com.preemptive.dasho.Preconditions3;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class BasicHttpEntity
extends AbstractHttpEntity {
    private InputStream content;
    private long contentLength = -1L;

    @Override
    public long getContentLength() {
        return this.contentLength;
    }

    @Override
    public InputStream getContent() throws IllegalStateException {
        Preconditions3.checkState(this.content != null, "Content has not been provided");
        return this.content;
    }

    @Override
    public boolean isRepeatable() {
        return false;
    }

    public void setContentLength(long param1) {
        this.contentLength = param1;
    }

    public void setContent(InputStream param1) {
        this.content = param1;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void writeTo(OutputStream param1) throws IOException {
        ArgumentAssertions.checkNotNull(param1, "Output stream");
        InputStream v2 = this.getContent();
        byte[] v3 = new byte[4096];
        while (true) {
            int v4;
            if ((v4 = v2.read(v3)) == -1) {
                v2.close();
                return;
            }
            param1.write(v3, 0, v4);
        }
    }

    @Override
    public boolean isStreaming() {
        if (this.content == null) return false;
        if (this.content == EmptyInputStream.INSTANCE) return false;
        return true;
    }
}

