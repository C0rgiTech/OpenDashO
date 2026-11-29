package com.preemptive.dasho;

import com.preemptive.dasho.ByteChunk;

public class ByteArrayHolder
implements ByteChunk {
    private byte[] bytes;

    public ByteArrayHolder(byte[] param1) {
        this(param1, 0, param1.length);
    }

    public ByteArrayHolder(byte[] param1, int param2, int param3) {
        this.bytes = new byte[param3];
        System.arraycopy(param1, param2, this.bytes, 0, param3);
    }

    public byte[] getBytes() {
        return this.bytes;
    }
}

