package com.preemptive.dasho;

import com.preemptive.dasho.GrowableCharBuffer;
import java.io.IOException;

public interface BytecodeSink {
    public void encodeBytes(byte[] var1, int var2, int var3) throws IOException;

    public void writeByte(int var1) throws IOException;

    public void writeString(String var1) throws IOException;

    public void writeEntry(GrowableCharBuffer var1) throws IOException;

    public void flush() throws IOException;
}

