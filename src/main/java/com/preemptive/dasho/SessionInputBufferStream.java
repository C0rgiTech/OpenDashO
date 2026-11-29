package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.AvailableLength;
import com.preemptive.dasho.SessionInputBuffer;
import java.io.IOException;
import java.io.InputStream;

public class SessionInputBufferStream
extends InputStream {
    private final SessionInputBuffer buffer;
    private boolean sessionInputBuffer = false;

    public SessionInputBufferStream(SessionInputBuffer param1) {
        this.buffer = ArgumentAssertions.checkNotNull(param1, "Session input buffer");
    }

    @Override
    public int available() throws IOException {
        if (this.buffer instanceof AvailableLength) {
            return ((AvailableLength)((Object)this.buffer)).available();
        }
        return 0;
    }

    @Override
    public void close() throws IOException {
        this.sessionInputBuffer = true;
    }

    @Override
    public int read() throws IOException {
        if (this.sessionInputBuffer) {
            return -1;
        }
        int n = this.buffer.read();
        return n;
    }

    @Override
    public int read(byte[] param1, int param2, int param3) throws IOException {
        if (this.sessionInputBuffer) {
            return -1;
        }
        int n = this.buffer.read(param1, param2, param3);
        return n;
    }
}

