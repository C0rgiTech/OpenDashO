package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.http.EntityWrapper;
import com.preemptive.dasho.support.io.ResourceHandleStub;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class BufferedResourceEntry
extends EntityWrapper {
    private final byte[] cachedBytes;

    public BufferedResourceEntry(ResourceHandleStub param1) throws IOException {
        super(param1);
        if (!param1.isRepeatable() || param1.getContentLength() < 0L) {
            this.cachedBytes = null;
            return;
        }
        ByteArrayOutputStream v2 = new ByteArrayOutputStream();
        param1.writeTo(v2);
        v2.flush();
        this.cachedBytes = v2.toByteArray();
    }

    @Override
    public long getContentLength() {
        long l;
        if (this.cachedBytes != null) {
            l = this.cachedBytes.length;
            return l;
        }
        l = super.getContentLength();
        return l;
    }

    @Override
    public InputStream getContent() throws IOException {
        InputStream inputStream;
        if (this.cachedBytes != null) {
            inputStream = new ByteArrayInputStream(this.cachedBytes);
            return inputStream;
        }
        inputStream = super.getContent();
        return inputStream;
    }

    @Override
    public boolean isContainer() {
        if (this.cachedBytes != null) return false;
        if (!super.isContainer()) return false;
        return true;
    }

    @Override
    public boolean isRepeatable() {
        return true;
    }

    @Override
    public void writeTo(OutputStream param1) throws IOException {
        ArgumentAssertions.checkNotNull(param1, "Output stream");
        if (this.cachedBytes != null) {
            param1.write(this.cachedBytes);
            return;
        }
        super.writeTo(param1);
    }

    @Override
    public boolean isStreaming() {
        if (this.cachedBytes != null) return false;
        if (!super.isStreaming()) return false;
        return true;
    }
}
