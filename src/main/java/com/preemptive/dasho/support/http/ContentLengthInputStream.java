package com.preemptive.dasho.support.http;

import com.preemptive.dasho.annotations.NonNull;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;

public class ContentLengthInputStream
extends InputStream {
    private int contentLength;
    @NonNull
    private final RandomAccessFile buffer;

    public ContentLengthInputStream(@NonNull RandomAccessFile param1, int param2) {
        this.contentLength = param2;
        this.buffer = param1;
    }

    @Override
    public int read() throws IOException {
        this.buffer.seek(this.contentLength);
        ++this.contentLength;
        return this.buffer.read();
    }

    @Override
    public int read(byte[] param1) throws IOException {
        this.buffer.seek(this.contentLength);
        int v2 = this.buffer.read(param1);
        this.contentLength += v2;
        return v2;
    }

    @Override
    public int read(byte[] param1, int param2, int param3) throws IOException {
        this.buffer.seek(this.contentLength);
        int v4 = this.buffer.read(param1, param2, param3);
        this.contentLength += v4;
        return v4;
    }

    @Override
    public long skip(long param1) throws IOException {
        int v3 = Math.min((int)param1, this.available());
        this.contentLength += v3;
        return v3;
    }

    @Override
    public int available() throws IOException {
        return (int)this.buffer.length() - this.contentLength;
    }

    @Override
    public boolean markSupported() {
        return false;
    }
}
