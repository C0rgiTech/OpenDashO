package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.crypto.StreamCipher;

public class ChecksummedBuffer {
    public byte[] buffer;
    public int length;
    public boolean flushed;
    public StreamCipher checksum;

    public int getChecksum() {
        return this.checksum.getBlockSize();
    }

    public void resetBuffer() {
        int v1 = 0;
        while (v1 < this.buffer.length) {
            this.buffer[v1] = 0;
            ++v1;
        }
        this.length = 0;
        this.checksum.reset();
    }
}
