package com.preemptive.dasho;

import com.preemptive.dasho.BlockCipherPadding;
import com.preemptive.dasho.ByteChunk;
import com.preemptive.dasho.ChecksummedBuffer;
import com.preemptive.dasho.DashOException;
import com.preemptive.dasho.DashORuntimeException;
import com.preemptive.dasho.DelegatingRandomProvider;
import com.preemptive.dasho.StreamCipher;

public class AesDecrypter
extends ChecksummedBuffer {
    public BlockCipherPadding keySize;

    public AesDecrypter(StreamCipher param1, BlockCipherPadding param2) {
        this.checksum = param1;
        this.keySize = param2;
        this.buffer = new byte[param1.getBlockSize()];
        this.length = 0;
    }

    public void init(boolean param1, ByteChunk param2) throws IllegalArgumentException {
        this.flushed = param1;
        this.resetBuffer();
        if (param2 instanceof DelegatingRandomProvider) {
            DelegatingRandomProvider v3 = (DelegatingRandomProvider)param2;
            this.keySize.init(v3.getSecureRandom());
            this.checksum.init(param1, v3.getDelegate());
            return;
        }
        this.keySize.init(null);
        this.checksum.init(param1, param2);
    }

    public int getBlockSize(int param1) {
        int v2 = param1 + this.length;
        int v3 = v2 % this.buffer.length;
        if (v3 == 0) {
            if (this.flushed) {
                return v2 + this.buffer.length;
            }
            return v2;
        }
        return v2 - v3 + this.buffer.length;
    }

    public int getKeySize(int param1) {
        int v2 = param1 + this.length;
        int v3 = v2 % this.buffer.length;
        if (v3 == 0) {
            return v2 - this.buffer.length;
        }
        return v2 - v3;
    }

    public int processBytes(byte[] param1, int param2, int param3, byte[] param4, int param5) throws DashORuntimeException, IllegalStateException {
        if (param3 < 0) {
            throw new IllegalArgumentException("Can't have a negative input length!");
        }
        int v6 = this.getChecksum();
        int v7 = this.getKeySize(param3);
        if (v7 > 0 && param5 + v7 > param4.length) {
            throw new DashORuntimeException("output buffer too short");
        }
        int v8 = 0;
        int v9 = this.buffer.length - this.length;
        if (param3 > v9) {
            System.arraycopy(param1, param2, this.buffer, this.length, v9);
            v8 = 0 + this.checksum.processBlocks(this.buffer, 0, param4, param5);
            this.length = 0;
            param3 -= v9;
            param2 += v9;
            while (param3 > this.buffer.length) {
                v8 += this.checksum.processBlocks(param1, param2, param4, param5 + v8);
                param3 -= v6;
                param2 += v6;
            }
        }
        System.arraycopy(param1, param2, this.buffer, this.length, param3);
        this.length += param3;
        return v8;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public int doFinal(byte[] param1, int param2) throws DashORuntimeException, IllegalStateException, DashOException {
        int v4;
        block6: {
            Throwable v52;
            block4: {
                block7: {
                    int v3;
                    block5: {
                        v3 = this.checksum.getBlockSize();
                        v4 = 0;
                        if (!this.flushed) break block5;
                        if (this.length != v3) break block6;
                        if (param2 + 2 * v3 > param1.length) {
                            this.resetBuffer();
                            throw new DashORuntimeException("output buffer too short");
                        }
                        break block7;
                    }
                    if (this.length != v3) {
                        this.resetBuffer();
                        throw new DashORuntimeException("last block incomplete in decryption");
                    }
                    v4 = this.checksum.processBlocks(this.buffer, 0, this.buffer, 0);
                    this.length = 0;
                    try {
                        System.arraycopy(this.buffer, 0, param1, param2, v4 -= this.keySize.padCount(this.buffer));
                    }
                    catch (Throwable v53) {
                        v52 = v53;
                        break block4;
                    }
                    this.resetBuffer();
                    return v4;
                }
                v4 = this.checksum.processBlocks(this.buffer, 0, param1, param2);
                this.length = 0;
                break block6;
            }
            this.resetBuffer();
            throw new IllegalStateException(v52);
        }
        this.keySize.addPadding(this.buffer, this.length);
        v4 += this.checksum.processBlocks(this.buffer, 0, param1, param2 + v4);
        this.resetBuffer();
        return v4;
    }
}

