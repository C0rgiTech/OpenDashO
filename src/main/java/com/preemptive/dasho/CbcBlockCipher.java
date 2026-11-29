package com.preemptive.dasho;

import com.preemptive.dasho.ByteArrayFiller;
import com.preemptive.dasho.ByteArraySlice;
import com.preemptive.dasho.ByteChunk;
import com.preemptive.dasho.DashORuntimeException;
import com.preemptive.dasho.StreamCipher;

public class CbcBlockCipher
implements StreamCipher {
    private byte[] byteField;
    private byte[] buffer;
    private byte[] mac;
    private int blockSize;
    private StreamCipher cipher = null;
    private boolean encrypting;

    public CbcBlockCipher(StreamCipher param1) {
        this.cipher = param1;
        this.blockSize = param1.getBlockSize();
        this.byteField = new byte[this.blockSize];
        this.buffer = new byte[this.blockSize];
        this.mac = new byte[this.blockSize];
    }

    public void init(boolean param1, ByteChunk param2) throws IllegalArgumentException {
        this.encrypting = param1;
        if (param2 instanceof ByteArraySlice) {
            ByteArraySlice v3 = (ByteArraySlice)param2;
            byte[] v4 = v3.getData();
            if (v4.length != this.blockSize) {
                throw new IllegalArgumentException("initialisation vector must be the same length as block size");
            }
            System.arraycopy(v4, 0, this.byteField, 0, v4.length);
            this.reset();
            this.cipher.init(param1, v3.getSource());
            return;
        }
        this.reset();
        this.cipher.init(param1, param2);
    }

    public int getBlockSize() {
        return this.cipher.getBlockSize();
    }

    public int processBlocks(byte[] param1, int param2, byte[] param3, int param4) throws DashORuntimeException, IllegalStateException {
        int n;
        block1: {
            if (!this.encrypting) break block1;
            n = this.processBlock(param1, param2, param3, param4);
            return n;
        }
        n = this.processFinalBlock(param1, param2, param3, param4);
        return n;
    }

    public void reset() {
        System.arraycopy(this.byteField, 0, this.buffer, 0, this.byteField.length);
        ByteArrayFiller.fill(this.mac, (byte)0);
        this.cipher.reset();
    }

    private final int processBlock(byte[] param1, int param2, byte[] param3, int param4) throws DashORuntimeException, IllegalStateException {
        if (param2 + this.blockSize > param1.length) {
            throw new DashORuntimeException("input buffer too short");
        }
        int v5 = 0;
        while (true) {
            if (v5 >= this.blockSize) {
                v5 = this.cipher.processBlocks(this.buffer, 0, param3, param4);
                System.arraycopy(param3, param4, this.buffer, 0, this.buffer.length);
                return v5;
            }
            int n = v5;
            this.buffer[n] = (byte)(this.buffer[n] ^ param1[param2 + v5]);
            ++v5;
        }
    }

    private final int processFinalBlock(byte[] param1, int param2, byte[] param3, int param4) throws DashORuntimeException, IllegalStateException {
        if (param2 + this.blockSize > param1.length) {
            throw new DashORuntimeException("input buffer too short");
        }
        System.arraycopy(param1, param2, this.mac, 0, this.blockSize);
        int v5 = this.cipher.processBlocks(param1, param2, param3, param4);
        for (int v62 = 0; v62 < this.blockSize; ++v62) {
            int n = param4 + v62;
            param3[n] = (byte)(param3[n] ^ this.buffer[v62]);
        }
        this.buffer = this.mac;
        byte[] v62 = new byte[this.blockSize];
        System.arraycopy(param3, param4, v62, 0, this.blockSize);
        this.mac = v62;
        return v5;
    }
}

