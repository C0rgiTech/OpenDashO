package com.preemptive.dasho;

import com.preemptive.dasho.ByteBufferUtil;
import java.io.OutputStream;
import java.nio.ByteBuffer;

public class ByteBufferOutputStream
extends OutputStream {
    public final ByteBuffer buffer;

    public ByteBufferOutputStream(ByteBuffer param1) {
        this.buffer = param1;
    }

    @Override
    public void close() {
    }

    @Override
    public void flush() {
    }

    @Override
    public void write(byte[] param1) {
        this.write(param1, 0, param1.length);
    }

    @Override
    public void write(byte[] param1, int param2, int param3) {
        ByteBufferUtil.putBytes(this.buffer, param1, param2, param3);
    }

    @Override
    public void write(int param1) {
        ByteBufferUtil.putByte(this.buffer, (byte)param1);
    }
}

