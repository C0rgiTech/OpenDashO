package com.preemptive.dasho.support.io;

import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;

public class ExposedByteArrayOutputStream
extends ByteArrayOutputStream {
    public ExposedByteArrayOutputStream() {
    }

    public ExposedByteArrayOutputStream(int param1) {
        super(param1);
    }

    public byte[] getBuffer() {
        return this.buf;
    }

    public int getCount() {
        return this.count;
    }

    public void setCount(int param1) {
        this.count = param1;
    }

    public String decodeAsString(Charset param1) {
        return new String(this.buf, 0, this.count, param1);
    }
}
