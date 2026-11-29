package com.preemptive.dasho;

import com.preemptive.dasho.GrowableCharBuffer;
import java.io.IOException;

public interface SessionInputBuffer {
    public int read(byte[] var1, int var2, int var3) throws IOException;

    public int read() throws IOException;

    public int readLine(GrowableCharBuffer var1) throws IOException;
}

