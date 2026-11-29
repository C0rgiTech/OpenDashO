package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.io.BytecodeSink;
import java.io.IOException;
import java.io.OutputStream;

public class SessionOutputStream
extends OutputStream {
    private final BytecodeSink sessionOutputBuffer;
    private final long contentLength;
    private long written;
    private boolean closed;

    public SessionOutputStream(BytecodeSink param1, long param2) {
        this.sessionOutputBuffer = ArgumentAssertions.checkNotNull(param1, "Session output buffer");
        this.contentLength = ArgumentAssertions.checkPositiveLong(param2, "Content length");
    }

    @Override
    public void close() throws IOException {
        if (!this.closed) {
            this.closed = true;
            this.sessionOutputBuffer.flush();
        }
    }

    @Override
    public void flush() throws IOException {
        this.sessionOutputBuffer.flush();
    }

    @Override
    public void write(byte[] param1, int param2, int param3) throws IOException {
        int v6;
        if (this.closed) {
            throw new IOException("Attempted write to closed stream.");
        }
        if (this.written < this.contentLength) {
            v6 = param3;
            long v4 = this.contentLength - this.written;
            if ((long)v6 > v4) {
                v6 = (int)v4;
            }
        } else {
            return;
        }
        this.sessionOutputBuffer.encodeBytes(param1, param2, v6);
        this.written += (long)v6;
    }

    @Override
    public void write(byte[] param1) throws IOException {
        this.write(param1, 0, param1.length);
    }

    @Override
    public void write(int param1) throws IOException {
        if (this.closed) {
            throw new IOException("Attempted write to closed stream.");
        }
        if (this.written >= this.contentLength) return;
        this.sessionOutputBuffer.writeByte(param1);
        ++this.written;
    }
}
