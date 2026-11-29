package com.preemptive.dasho.support.http;

import java.io.IOException;
import java.io.InputStream;
import java.io.PushbackInputStream;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;
import java.util.zip.ZipException;

public class GzipInputStream
extends InputStream {
    private final InputStream inputStreamField;

    public GzipInputStream(InputStream param1) throws IOException {
        PushbackInputStream v2 = new PushbackInputStream(param1, 2);
        int v3 = v2.read();
        int v4 = v2.read();
        if (v3 == -1 || v4 == -1) {
            throw new ZipException("Unexpected end of stream");
        }
        v2.unread(v4);
        v2.unread(v3);
        boolean v5 = true;
        int v6 = v3 & 0xFF;
        int v7 = v6 & 0xF;
        int v8 = v6 >> 4 & 0xF;
        int v9 = v4 & 0xFF;
        if (v7 == 8 && v8 <= 7 && (v6 << 8 | v9) % 31 == 0) {
            v5 = false;
        }
        this.inputStreamField = new InflateStream(v2, new Inflater(v5));
    }

    @Override
    public int read() throws IOException {
        return this.inputStreamField.read();
    }

    @Override
    public int read(byte[] param1) throws IOException {
        return this.inputStreamField.read(param1);
    }

    @Override
    public int read(byte[] param1, int param2, int param3) throws IOException {
        return this.inputStreamField.read(param1, param2, param3);
    }

    @Override
    public long skip(long param1) throws IOException {
        return this.inputStreamField.skip(param1);
    }

    @Override
    public int available() throws IOException {
        return this.inputStreamField.available();
    }

    @Override
    public void mark(int param1) {
        this.inputStreamField.mark(param1);
    }

    @Override
    public void reset() throws IOException {
        this.inputStreamField.reset();
    }

    @Override
    public boolean markSupported() {
        return this.inputStreamField.markSupported();
    }

    @Override
    public void close() throws IOException {
        this.inputStreamField.close();
    }

    public static class InflateStream
    extends InflaterInputStream {
        private boolean closed = false;

        public InflateStream(InputStream param1, Inflater param2) {
            super(param1, param2);
        }

        @Override
        public void close() throws IOException {
            if (this.closed) {
                return;
            }
            this.closed = true;
            this.inf.end();
            super.close();
        }
    }
}
