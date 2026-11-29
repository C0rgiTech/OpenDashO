package com.preemptive.dasho;

import com.preemptive.dasho.ByteChunk;

public class ByteArraySlice
implements ByteChunk {
    private byte[] data;
    private ByteChunk source;

    public ByteArraySlice(ByteChunk param1, byte[] param2) {
        this(param1, param2, 0, param2.length);
    }

    public ByteArraySlice(ByteChunk param1, byte[] param2, int param3, int param4) {
        this.data = new byte[param4];
        this.source = param1;
        System.arraycopy(param2, param3, this.data, 0, param4);
    }

    public byte[] getData() {
        return this.data;
    }

    public ByteChunk getSource() {
        return this.source;
    }
}

