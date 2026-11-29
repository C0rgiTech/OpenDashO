package com.preemptive.dasho;

import com.preemptive.dasho.DexInstructionReader;
import com.preemptive.dasho.MessageException;
import com.preemptive.dasho.NonNull;

public class DexBuffer2 {
    @NonNull
    public final byte[] buf;
    public final int baseOffset;

    public DexBuffer2(@NonNull byte[] param1) {
        this(param1, 0);
    }

    public DexBuffer2(@NonNull byte[] param1, int param2) {
        this.buf = param1;
        this.baseOffset = param2;
    }

    public int readSmallUint(int param1) {
        int v3;
        byte[] v2 = this.buf;
        if ((v3 = v2[param1 += this.baseOffset] & 0xFF | (v2[param1 + 1] & 0xFF) << 8 | (v2[param1 + 2] & 0xFF) << 16 | v2[param1 + 3] << 24) < 0) {
            throw new MessageException("Encountered small uint that is out of range at offset 0x%x", param1);
        }
        return v3;
    }

    public int readOptionalUint(int param1) {
        int v3;
        byte[] v2 = this.buf;
        if ((v3 = v2[param1 += this.baseOffset] & 0xFF | (v2[param1 + 1] & 0xFF) << 8 | (v2[param1 + 2] & 0xFF) << 16 | v2[param1 + 3] << 24) < -1) {
            throw new MessageException("Encountered optional uint that is out of range at offset 0x%x", param1);
        }
        return v3;
    }

    public int readUshort(int param1) {
        byte[] v2 = this.buf;
        return v2[param1 += this.baseOffset] & 0xFF | (v2[param1 + 1] & 0xFF) << 8;
    }

    public int readByte(int param1) {
        return this.buf[param1 + this.baseOffset] & 0xFF;
    }

    public long readLong(int param1) {
        byte[] v2 = this.buf;
        return (long)(v2[param1 += this.baseOffset] & 0xFF | (v2[param1 + 1] & 0xFF) << 8 | (v2[param1 + 2] & 0xFF) << 16) | ((long)v2[param1 + 3] & 0xFFL) << 24 | ((long)v2[param1 + 4] & 0xFFL) << 32 | ((long)v2[param1 + 5] & 0xFFL) << 40 | ((long)v2[param1 + 6] & 0xFFL) << 48 | (long)v2[param1 + 7] << 56;
    }

    public int readUlongAsInt(int param1) {
        long v3;
        byte[] v2 = this.buf;
        if ((v3 = (long)(v2[param1 += this.baseOffset] & 0xFF | (v2[param1 + 1] & 0xFF) << 8 | (v2[param1 + 2] & 0xFF) << 16) | ((long)v2[param1 + 3] & 0xFFL) << 24 | ((long)v2[param1 + 4] & 0xFFL) << 32 | ((long)v2[param1 + 5] & 0xFFL) << 40 | ((long)v2[param1 + 6] & 0xFFL) << 48 | (long)v2[param1 + 7] << 56) < 0L || v3 > Integer.MAX_VALUE) {
            throw new MessageException("Encountered out-of-range ulong at offset 0x%x", param1);
        }
        return (int)v3;
    }

    public int readInt(int param1) {
        byte[] v2 = this.buf;
        return v2[param1 += this.baseOffset] & 0xFF | (v2[param1 + 1] & 0xFF) << 8 | (v2[param1 + 2] & 0xFF) << 16 | v2[param1 + 3] << 24;
    }

    public int readShort(int param1) {
        byte[] v2 = this.buf;
        return v2[param1 += this.baseOffset] & 0xFF | v2[param1 + 1] << 8;
    }

    public int readSByte(int param1) {
        return this.buf[this.baseOffset + param1];
    }

    @NonNull
    public DexInstructionReader<? extends DexBuffer2> sliceAt(int param1) {
        return new DexInstructionReader<DexBuffer2>(this, param1);
    }

    public int getBaseOffset() {
        return this.baseOffset;
    }
}

