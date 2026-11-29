package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.AvailableLength;
import com.preemptive.dasho.ConnectionClosedException;
import com.preemptive.dasho.ExcludedMemberRuleSet;
import com.preemptive.dasho.GrowableCharBuffer;
import com.preemptive.dasho.MalformedChunkException;
import com.preemptive.dasho.MessageConstraints;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.SessionInputBuffer;
import com.preemptive.dasho.SessionInputParser;
import java.io.IOException;
import java.io.InputStream;

public class ChunkedInputStream
extends InputStream {
    private final SessionInputBuffer sessionInputBuffer;
    private final GrowableCharBuffer session;
    private final MessageConstraints constraints;
    private int state;
    private long position;
    private long chunkSize;
    private boolean eof = false;
    private boolean closed = false;
    private AttributeValue[] footers = new AttributeValue[0];

    public ChunkedInputStream(SessionInputBuffer param1, MessageConstraints param2) {
        this.sessionInputBuffer = ArgumentAssertions.checkNotNull(param1, "Session input buffer");
        this.chunkSize = 0L;
        this.session = new GrowableCharBuffer(16);
        this.constraints = param2 != null ? param2 : MessageConstraints.DEFAULT;
        this.state = 1;
    }

    @Override
    public int available() throws IOException {
        if (this.sessionInputBuffer instanceof AvailableLength) {
            int v1 = ((AvailableLength)((Object)this.sessionInputBuffer)).available();
            return (int)Math.min((long)v1, this.position - this.chunkSize);
        }
        return 0;
    }

    @Override
    public int read() throws IOException {
        int v1;
        if (this.closed) {
            throw new IOException("Attempted read from closed stream.");
        }
        if (this.eof) {
            return -1;
        }
        if (this.state != 2) {
            this.readChunkHeader();
            if (this.eof) {
                return -1;
            }
        }
        if ((v1 = this.sessionInputBuffer.read()) != -1) {
            ++this.chunkSize;
            if (this.chunkSize >= this.position) {
                this.state = 3;
            }
        }
        return v1;
    }

    @Override
    public int read(byte[] param1, int param2, int param3) throws IOException {
        int v4;
        if (this.closed) {
            throw new IOException("Attempted read from closed stream.");
        }
        if (this.eof) {
            return -1;
        }
        if (this.state != 2) {
            this.readChunkHeader();
            if (this.eof) {
                return -1;
            }
        }
        if ((v4 = this.sessionInputBuffer.read(param1, param2, (int)Math.min((long)param3, this.position - this.chunkSize))) != -1) {
            this.chunkSize += (long)v4;
            if (this.chunkSize < this.position) return v4;
            this.state = 3;
            return v4;
        }
        this.eof = true;
        throw new ExcludedMemberRuleSet("Truncated chunk (expected size: %,d; actual size: %,d)", this.position, this.chunkSize);
    }

    @Override
    public int read(byte[] param1) throws IOException {
        return this.read(param1, 0, param1.length);
    }

    private final void readChunkHeader() throws IOException {
        if (this.state == Integer.MAX_VALUE) {
            throw new MalformedChunkException("Corrupt data stream");
        }
        try {
            this.position = this.readChunk();
            if (this.position < 0L) {
                throw new MalformedChunkException("Negative chunk size");
            }
            this.state = 2;
            this.chunkSize = 0L;
            if (this.position != 0L) return;
            this.eof = true;
            this.close2();
            return;
        }
        catch (MalformedChunkException v1) {
            this.state = Integer.MAX_VALUE;
            throw v1;
        }
    }

    private final long readChunk() throws IOException {
        int v1 = this.state;
        switch (v1) {
            case 3: {
                this.session.clear();
                int v2 = this.sessionInputBuffer.readLine(this.session);
                if (v2 == -1) {
                    throw new MalformedChunkException("CRLF expected at end of chunk");
                }
                if (!this.session.isEmpty()) {
                    throw new MalformedChunkException("Unexpected content at the end of chunk");
                }
                this.state = 1;
            }
            case 1: {
                this.session.clear();
                int v3 = this.sessionInputBuffer.readLine(this.session);
                if (v3 == -1) {
                    throw new ConnectionClosedException("Premature end of chunk coded message body: closing chunk expected");
                }
                int v4 = this.session.lastIndexOf(59);
                if (v4 < 0) {
                    v4 = this.session.length();
                }
                String v5 = this.session.subSequence(0, v4);
                try {
                    return Long.parseLong(v5, 16);
                }
                catch (NumberFormatException numberFormatException) {
                    throw new MalformedChunkException("Bad chunk header: " + v5);
                }
            }
        }
        throw new IllegalStateException("Inconsistent codec state");
    }

    private final void close2() throws IOException {
        try {
            this.footers = SessionInputParser.parse(this.sessionInputBuffer, this.constraints.getMaxHeaderCount(), this.constraints.getMaxLineLength(), null);
        }
        catch (ParseException v1) {
            MalformedChunkException v2 = new MalformedChunkException("Invalid footer: " + v1.getMessage());
            v2.initCause(v1);
            throw v2;
        }
    }

    @Override
    public void close() throws IOException {
        Throwable v22;
        block5: {
            if (!this.closed) {
                block4: {
                    try {
                        if (this.eof || this.state == Integer.MAX_VALUE) break block4;
                        byte[] v1 = new byte[2048];
                        while (this.read(v1) >= 0) {
                        }
                    }
                    catch (Throwable v22x) {
                        v22 = v22x;
                        break block5;
                    }
                }
                this.eof = true;
                this.closed = true;
            }
            return;
        }
        this.eof = true;
        this.closed = true;
        if (v22 instanceof IOException) {
            throw (IOException)v22;
        }
        throw new IOException(v22);
    }
}

