package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AvailableLength;
import com.preemptive.dasho.ConnectionClosedException;
import com.preemptive.dasho.SessionInputBuffer;
import java.io.IOException;
import java.io.InputStream;

public class ContentLengthInputStream2
extends InputStream {
    private final long contentLength;
    private long pos = 0L;
    private boolean closed = false;
    private SessionInputBuffer sessionBuffer = null;

    public ContentLengthInputStream2(SessionInputBuffer param1, long param2) {
        this.sessionBuffer = ArgumentAssertions.checkNotNull(param1, "Session input buffer");
        this.contentLength = ArgumentAssertions.checkPositiveLong(param2, "Content length");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void close() throws IOException {
        if (this.closed) return;
        if (this.pos < this.contentLength) {
            byte[] v1 = new byte[2048];
            while (this.read(v1) >= 0) {
            }
        }
        this.closed = true;
    }

    @Override
    public int available() throws IOException {
        if (this.sessionBuffer instanceof AvailableLength) {
            int v1 = ((AvailableLength)((Object)this.sessionBuffer)).available();
            return Math.min(v1, (int)(this.contentLength - this.pos));
        }
        return 0;
    }

    @Override
    public int read() throws IOException {
        if (this.closed) {
            throw new IOException("Attempted read from closed stream.");
        }
        if (this.pos >= this.contentLength) {
            return -1;
        }
        int v1 = this.sessionBuffer.read();
        if (v1 == -1) {
            if (this.pos >= this.contentLength) return v1;
            throw new ConnectionClosedException("Premature end of Content-Length delimited message body (expected: %,d; received: %,d)", this.contentLength, this.pos);
        } else {
            ++this.pos;
        }
        return v1;
    }

    @Override
    public int read(byte[] param1, int param2, int param3) throws IOException {
        int v5;
        if (this.closed) {
            throw new IOException("Attempted read from closed stream.");
        }
        if (this.pos >= this.contentLength) {
            return -1;
        }
        int v4 = param3;
        if (this.pos + (long)param3 > this.contentLength) {
            v4 = (int)(this.contentLength - this.pos);
        }
        if ((v5 = this.sessionBuffer.read(param1, param2, v4)) != -1 || this.pos >= this.contentLength) {
            if (v5 <= 0) return v5;
            this.pos += (long)v5;
            return v5;
        }
        throw new ConnectionClosedException("Premature end of Content-Length delimited message body (expected: %,d; received: %,d)", this.contentLength, this.pos);
    }

    @Override
    public int read(byte[] param1) throws IOException {
        return this.read(param1, 0, param1.length);
    }

    @Override
    public long skip(long param1) throws IOException {
        if (param1 <= 0L) {
            return 0L;
        }
        byte[] v3 = new byte[2048];
        long v4 = Math.min(param1, this.contentLength - this.pos);
        long v6 = 0L;
        while (v4 > 0L) {
            int v8 = this.read(v3, 0, (int)Math.min(2048L, v4));
            if (v8 == -1) {
                return v6;
            }
            v6 += (long)v8;
            v4 -= (long)v8;
        }
        return v6;
    }
}

