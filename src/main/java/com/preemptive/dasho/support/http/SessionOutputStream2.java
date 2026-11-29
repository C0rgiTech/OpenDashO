package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.io.BytecodeSink;
import java.io.IOException;
import java.io.OutputStream;

public class SessionOutputStream2
extends OutputStream {
    private final BytecodeSink outputBuffer;
    private boolean closed = false;

    public SessionOutputStream2(BytecodeSink param1) {
        this.outputBuffer = ArgumentAssertions.checkNotNull(param1, "Session output buffer");
    }

    @Override
    public void close() throws IOException {
        if (!this.closed) {
            this.closed = true;
            this.outputBuffer.flush();
        }
    }

    @Override
    public void flush() throws IOException {
        this.outputBuffer.flush();
    }

    @Override
    public void write(byte[] param1, int param2, int param3) throws IOException {
        if (this.closed) {
            throw new IOException("Attempted write to closed stream.");
        }
        this.outputBuffer.encodeBytes(param1, param2, param3);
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
        this.outputBuffer.writeByte(param1);
    }
}
