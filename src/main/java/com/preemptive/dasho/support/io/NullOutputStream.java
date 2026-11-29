package com.preemptive.dasho.support.io;

import java.io.IOException;
import java.io.OutputStream;

public class NullOutputStream
extends OutputStream {
    public static final NullOutputStream INSTANCE = new NullOutputStream();

    @Deprecated
    public NullOutputStream() {
    }

    @Override
    public void write(byte[] param1, int param2, int param3) {
    }

    @Override
    public void write(int param1) {
    }

    @Override
    public void write(byte[] param1) throws IOException {
    }
}
