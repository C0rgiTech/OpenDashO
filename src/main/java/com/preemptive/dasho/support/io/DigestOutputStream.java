package com.preemptive.dasho.support.io;

import java.io.IOException;
import java.io.OutputStream;
import java.security.MessageDigest;

public class DigestOutputStream
extends OutputStream {
    private final MessageDigest messageDigest;
    private boolean closed;
    private byte[] digestBytes;

    public DigestOutputStream(MessageDigest param1) {
        this.messageDigest = param1;
        this.messageDigest.reset();
    }

    @Override
    public void write(int param1) throws IOException {
        if (this.closed) {
            throw new IOException("Stream has been already closed");
        }
        this.messageDigest.update((byte)param1);
    }

    @Override
    public void write(byte[] param1, int param2, int param3) throws IOException {
        if (this.closed) {
            throw new IOException("Stream has been already closed");
        }
        this.messageDigest.update(param1, param2, param3);
    }

    @Override
    public void close() throws IOException {
        if (this.closed) {
            return;
        }
        this.closed = true;
        this.digestBytes = this.messageDigest.digest();
        super.close();
    }

    public byte[] getDigest() {
        return this.digestBytes;
    }
}
