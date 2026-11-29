package com.preemptive.dasho.support.io;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import java.nio.charset.Charset;

public class WriterOutputStream
extends OutputStream {
    public final Writer writer;
    public final Charset charset;
    private final byte[] buffer = new byte[1];

    public WriterOutputStream(Writer param1) {
        this.writer = param1;
        this.charset = null;
    }

    @Override
    public void close() throws IOException {
        this.writer.close();
    }

    @Override
    public void flush() throws IOException {
        this.writer.flush();
    }

    @Override
    public void write(byte[] param1) throws IOException {
        if (this.charset == null) {
            this.writer.write(new String(param1));
        } else {
            this.writer.write(new String(param1, this.charset));
        }
    }

    @Override
    public void write(byte[] param1, int param2, int param3) throws IOException {
        if (this.charset == null) {
            this.writer.write(new String(param1, param2, param3));
            return;
        }
        this.writer.write(new String(param1, param2, param3, this.charset));
    }

    @Override
    public synchronized void write(int param1) throws IOException {
        this.buffer[0] = (byte)param1;
        this.write(this.buffer);
    }
}
