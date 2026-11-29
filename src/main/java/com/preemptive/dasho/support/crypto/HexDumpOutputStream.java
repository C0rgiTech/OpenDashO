package com.preemptive.dasho.support.crypto;

import com.preemptive.dasho.support.io.BytecodeSink;
import java.io.IOException;
import java.io.OutputStream;

public class HexDumpOutputStream
extends OutputStream {
    private final BytecodeSink sink;
    private final byte[] buffer;
    private int bufferCount = 0;
    private boolean closed = false;
    private boolean flushed = false;

    public HexDumpOutputStream(int param1, BytecodeSink param2) {
        this.buffer = new byte[param1];
        this.sink = param2;
    }

    public void flushRemainder() throws IOException {
        if (this.bufferCount > 0) {
            this.sink.writeString(Integer.toHexString(this.bufferCount));
            this.sink.encodeBytes(this.buffer, 0, this.bufferCount);
            this.sink.writeString("");
            this.bufferCount = 0;
        }
    }

    public void writeBuffer(byte[] param1, int param2, int param3) throws IOException {
        this.sink.writeString(Integer.toHexString(this.bufferCount + param3));
        this.sink.encodeBytes(this.buffer, 0, this.bufferCount);
        this.sink.encodeBytes(param1, param2, param3);
        this.sink.writeString("");
        this.bufferCount = 0;
    }

    public void flushBuffer() throws IOException {
        this.sink.writeString("0");
        this.sink.writeString("");
    }

    public void close2() throws IOException {
        if (!this.closed) {
            this.flushRemainder();
            this.flushBuffer();
            this.closed = true;
        }
    }

    @Override
    public void write(int param1) throws IOException {
        if (this.flushed) {
            throw new IOException("Attempted write to closed stream.");
        }
        this.buffer[this.bufferCount] = (byte)param1;
        ++this.bufferCount;
        if (this.bufferCount != this.buffer.length) return;
        this.flushRemainder();
    }

    @Override
    public void write(byte[] param1) throws IOException {
        this.write(param1, 0, param1.length);
    }

    @Override
    public void write(byte[] param1, int param2, int param3) throws IOException {
        if (this.flushed) {
            throw new IOException("Attempted write to closed stream.");
        }
        if (param3 >= this.buffer.length - this.bufferCount) {
            this.writeBuffer(param1, param2, param3);
            return;
        }
        System.arraycopy(param1, param2, this.buffer, this.bufferCount, param3);
        this.bufferCount += param3;
    }

    @Override
    public void flush() throws IOException {
        this.flushRemainder();
        this.sink.flush();
    }

    @Override
    public void close() throws IOException {
        if (!this.flushed) {
            this.flushed = true;
            this.close2();
            this.sink.flush();
        }
    }
}
