package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.crypto.EncryptionSession;
import com.preemptive.dasho.cryptlib.EncryptionException;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class EncryptingOutputStream
extends BufferedOutputStream {
    private final EncryptionSession cipher;
    private final byte[] macBuffer;
    private final byte[] buffer;
    private int offset;
    private int blockCount;

    public EncryptingOutputStream(OutputStream param1, String param2, String param3) throws IOException, EncryptionException {
        super(param1);
        this.cipher = new EncryptionSession(param2, param3);
        int v4 = this.cipher.getBlockSize();
        this.macBuffer = new byte[256 * v4];
        this.buffer = new byte[257 * v4];
        this.offset = 0;
        this.blockCount = 0;
        byte[] v5 = this.cipher.createHeader();
        super.write(v5, 0, v5.length);
    }

    private final void finishBlock() throws IOException, EncryptionException {
        int v1 = this.cipher.getBlockSize();
        int v2 = (this.offset - this.blockCount) / v1 * v1;
        if (v2 <= 0) {
            return;
        }
        int v3 = this.cipher.update(this.macBuffer, this.blockCount, v2, this.buffer);
        if (v3 <= 0) {
            return;
        }
        super.write(this.buffer, 0, v3);
        this.blockCount += v3;
        if (this.blockCount == this.offset) {
            this.blockCount = 0;
            this.offset = 0;
        }
    }

    @Override
    public void write(int param1) throws IOException {
        if (this.macBuffer.length <= this.offset) {
            try {
                this.finishBlock();
            }
            catch (EncryptionException v2) {
                throw (IOException)new IOException("Unable to encrypt output stream").initCause(v2);
            }
        }
        this.macBuffer[this.offset++] = (byte)(param1 & 0xFF);
    }

    @Override
   public void write(byte[] param1, int param2, int param3) throws IOException {
      if ((param2 | param3 | param1.length - param2 | param1.length - (param2 + param3)) < 0) {
         throw new IndexOutOfBoundsException();
      } else {
         int v4 = 0;

         while (v4 < param3) {
            if (this.offset >= this.macBuffer.length) {
               try {
                  this.finishBlock();
               } catch (EncryptionException var6) {
                  throw (IOException)new IOException("Unable to encrypt output stream").initCause(var6);
               }
            }

            int v5 = Math.min(this.macBuffer.length - this.offset, param3 - v4);
            System.arraycopy(param1, param2 + v4, this.macBuffer, this.offset, v5);
            this.offset += v5;
            v4 += v5;
         }
      }
   }

    @Override
    public void flush() throws IOException {
        try {
            this.finishBlock();
            super.flush();
            return;
        }
        catch (EncryptionException v1) {
            throw (IOException)new IOException("Unable to encrypt output stream").initCause(v1);
        }
    }

    @Override
    public void close() throws IOException {
        int v1;
        try {
            v1 = this.cipher.doFinal(this.macBuffer, this.blockCount, this.offset - this.blockCount, this.buffer);
        }
        catch (EncryptionException v22) {
            throw (IOException)new IOException("Unable to encrypt output stream").initCause(v22);
        }
        super.write(this.buffer, 0, v1);
        this.offset = 0;
        this.blockCount = 0;
        super.close();
    }
}
