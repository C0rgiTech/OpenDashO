package com.preemptive.dasho.support.crypto;

import com.preemptive.dasho.support.io.ByteChunk;
import com.preemptive.dasho.support.logging.DashORuntimeException;

public interface StreamCipher {
    public void init(boolean var1, ByteChunk var2) throws IllegalArgumentException;

    public int getBlockSize();

    public int processBlocks(byte[] var1, int var2, byte[] var3, int var4) throws DashORuntimeException, IllegalStateException;

    public void reset();
}
