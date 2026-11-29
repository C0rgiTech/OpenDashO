package com.preemptive.dasho.support.io;

import java.io.InputStream;

public final class EmptyInputStream
extends InputStream {
    public static final EmptyInputStream INSTANCE = new EmptyInputStream();

    private EmptyInputStream() {
    }

    @Override
    public int available() {
        return 0;
    }

    @Override
    public void close() {
    }

    @Override
    public void mark(int param1) {
    }

    @Override
    public boolean markSupported() {
        return true;
    }

    @Override
    public int read() {
        return -1;
    }

    @Override
    public int read(byte[] param1) {
        return -1;
    }

    @Override
    public int read(byte[] param1, int param2, int param3) {
        return -1;
    }

    @Override
    public void reset() {
    }

    @Override
    public long skip(long param1) {
        return 0L;
    }
}
