package com.preemptive.dasho.support.io;

import com.preemptive.dasho.bytecode.model.BytecodeProcessingException;
import com.preemptive.dasho.support.crypto.CryptoHelper;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;

public class EncryptedInputStream
extends InputStream {
    private final InputStream inputStreamField;
    private final CryptoHelper header;
    private final byte[] inBuffer;
    private byte[] outBuffer;
    private int outPosition = 0;
    private int inPosition;
    private int inLimit;
    private boolean eof;
    private boolean headerParsed;
    private boolean closed;

    public static InputStream readRequired(InputStream param0, String param1, String param2) throws IOException, BytecodeProcessingException {
        InputStream v3 = EncryptedInputStream.ensureMarkSupported(param0);
        CryptoHelper v4 = EncryptedInputStream.createHeader(v3, param1, param2);
        if (v4 == null) {
            throw new BytecodeProcessingException("Stream was not encrypted");
        }
        return new EncryptedInputStream(v3, v4);
    }

    public static InputStream readOptional(InputStream param0, String param1, String param2) throws IOException, BytecodeProcessingException {
        InputStream v3 = EncryptedInputStream.ensureMarkSupported(param0);
        CryptoHelper v4 = EncryptedInputStream.createHeader(v3, param1, param2);
        if (v4 == null) {
            return v3;
        }
        return new EncryptedInputStream(v3, v4);
    }

    private static InputStream ensureMarkSupported(InputStream param0) {
        InputStream inputStream;
        if (param0.markSupported()) {
            inputStream = param0;
            return inputStream;
        }
        inputStream = new BufferedInputStream(param0);
        return inputStream;
    }

    private EncryptedInputStream(InputStream param1, CryptoHelper param2) {
        this.inputStreamField = param1;
        this.header = param2;
        int v3 = param2.getBlockSize();
        this.inBuffer = new byte[256 * v3];
        this.outBuffer = new byte[257 * v3];
        this.inPosition = 0;
        this.inLimit = 0;
    }

    private static CryptoHelper createHeader(InputStream param0, String param1, String param2) throws IOException, BytecodeProcessingException {
        GzipHeader v3 = EncryptedInputStream.readHeader(param0);
        if (v3 == null) {
            return null;
        }
        if (param1 == null) throw new BytecodeProcessingException("Stream appears to be encrypted, but decryption is not configured correctly.");
        if (param2 == null) {
            throw new BytecodeProcessingException("Stream appears to be encrypted, but decryption is not configured correctly.");
        }
        CryptoHelper v4 = new CryptoHelper(param1, param2);
        int v5 = v4.getBlockSize();
        if (16 != v5) {
            throw new BytecodeProcessingException(String.format("Stream appears to be encrypted with the wrong block size (%d vs %d)", 16, v5));
        }
        int v6 = v3.headerLength + 16;
        long v7 = param0.skip(v6);
        if (v7 != (long)v6) {
            throw new BytecodeProcessingException("Unable to skip to start of encrypted data (" + v6 + ")");
        }
        if (CryptoHelper.DIGEST != null) {
            CryptoHelper.DIGEST.report("IV offset: " + v3.headerLength);
            CryptoHelper.initKey(CryptoHelper.DIGEST, "checkBuffer", v3.headerBytes);
        }
        v4.decryptInPlace(v3.headerBytes, v3.headerLength);
        return v4;
    }

    private static GzipHeader readHeader(InputStream param0) throws IOException {
        param0.mark(74);
        byte[] v1 = param0.readNBytes(37);
        param0.reset();
        if (v1.length < 37) {
            return null;
        }
        int chaffLength = CryptoHelper.decrypt(v1, 16);
        if (chaffLength < 1 || chaffLength > 16) { return null; }
        int ivOffset = 4 + chaffLength;
        if (CryptoHelper.encrypt(v1, 0) != CryptoHelper.crypt(v1, 4, chaffLength, v1, ivOffset, 16)) {
            return null;
        }
        return new GzipHeader(v1, ivOffset);
    }

    private final int read2() throws IOException, BytecodeProcessingException {
        int v1;
        this.inLimit = this.inPosition;
        if (this.closed) {
            return -1;
        }
        this.outPosition = this.inPosition;
        if (this.outBuffer.length - 16 <= this.outPosition + 4096) {
            this.outPosition = 0;
            this.inLimit = 0;
            this.inPosition = 0;
            this.eof = false;
        }
        if (CryptoHelper.DIGEST != null) {
            CryptoHelper.DIGEST.report(String.format("Reading into %d of %d ", this.outPosition, this.outBuffer.length));
        }
        if ((v1 = this.readBuffer(this.inBuffer)) >= this.inBuffer.length) {
            int v2 = this.header.encryptTo(this.inBuffer, 0, v1, this.outBuffer, this.outPosition);
            this.inPosition += v2;
            return v2;
        }
        this.closed = true;
        int v2 = this.header.decryptTo(this.inBuffer, 0, v1 == -1 ? 0 : v1, this.outBuffer, this.outPosition);
        this.inPosition += v2;
        if (v2 == 0) return -1;
        int n = v2;
        return n;
    }

    private final int readBuffer(byte[] param1) throws IOException {
        int n;
        int v2 = 0;
        while (true) {
            int v3;
            if (v2 >= param1.length || (v3 = this.inputStreamField.read(param1, v2, param1.length - v2)) == -1) {
                if (v2 == 0) {
                    n = -1;
                    break;
                }
                n = v2;
                break;
            }
            v2 += v3;
        }
        return n;
    }

    @Override
    public synchronized int read() throws IOException {
        IOException iOException;
        BytecodeProcessingException v22;
        block4: {
            if (this.inLimit >= this.inPosition) {
                int v1;
                try {
                    v1 = this.read2();
                }
                catch (BytecodeProcessingException v22x) {
                    v22 = v22x;
                    break block4;
                }
                if (v1 == -1) {
                    return -1;
                }
            }
            return 0xFF & this.outBuffer[this.inLimit++];
        }
        iOException = new IOException("Unable to decrypt input stream");
        iOException.initCause(v22);
        throw iOException;
    }

    private final long skip(long param1, HeaderParser2 param3) throws IOException, BytecodeProcessingException {
        long v4;
        int v6;
        for (v4 = 0L; v4 < param1 && (this.inLimit < this.inPosition || (v6 = this.read2()) != -1); v4 += (long)v6) {
            v6 = (int)Math.min((long)(this.inPosition - this.inLimit), param1 - v4);
            if (param3 != null) {
                param3.readHeaderBytes((int)v4, v6);
            }
            this.inLimit += v6;
        }
        return v4;
    }

    @Override
    public synchronized int read(final byte[] param1, final int param2, int param3) throws IOException {
        if ((param2 | param3 | param2 + param3 | param1.length - (param2 + param3)) < 0) {
            throw new IndexOutOfBoundsException();
        }
        if (param3 == 0) {
            return 0;
        }
        try {
            long v4 = this.skip(param3, new HeaderParser2(){

                @Override
                public void readHeaderBytes(int param12, int param22) {
                    System.arraycopy(EncryptedInputStream.this.outBuffer, EncryptedInputStream.this.inLimit, param1, param2 + param12, param22);
                }
            });
            if (v4 == 0L) return -1;
            int n = (int)v4;
            return n;
        }
        catch (BytecodeProcessingException v6) {
            throw (IOException)new IOException("Unable to decrypt input stream").initCause(v6);
        }
    }

    @Override
    public synchronized long skip(long param1) throws IOException {
        if (param1 <= 0L) {
            return 0L;
        }
        try {
            return this.skip(param1, null);
        }
        catch (BytecodeProcessingException v3) {
            throw (IOException)new IOException("Unable to decrypt input stream").initCause(v3);
        }
    }

    @Override
    public synchronized int available() {
        return this.inPosition - this.inLimit;
    }

    @Override
    public void close() throws IOException {
        this.headerParsed = true;
        this.inPosition = 0;
        this.inLimit = 0;
        this.eof = false;
        this.inputStreamField.close();
    }

    @Override
    public boolean markSupported() {
        return true;
    }

    @Override
    public synchronized void mark(int param1) {
        if (this.headerParsed) {
            return;
        }
        if (param1 < 0) {
            param1 = 0;
        }
        this.eof = true;
        int v2 = this.inLimit;
        int v3 = param1 + 4096 + 16;
        if (v3 > this.outBuffer.length) {
            byte[] v4 = new byte[v3];
            System.arraycopy(this.outBuffer, v2, v4, 0, this.inPosition - this.inLimit);
            this.outBuffer = v4;
        } else {
            System.arraycopy(this.outBuffer, v2, this.outBuffer, 0, this.inPosition - this.inLimit);
        }
        this.outPosition = 0;
        this.inLimit = 0;
        this.inPosition -= v2;
    }

    @Override
    public synchronized void reset() throws IOException {
        if (this.headerParsed) {
            throw new IOException("Stream closed");
        }
        if (this.eof) {
            this.inLimit = 0;
            return;
        }
        throw new IOException("Resetting to invalid mark");
    }

    private static interface HeaderParser2 {
        public void readHeaderBytes(int var1, int var2);
    }

    private static class GzipHeader {
        public byte[] headerBytes;
        public int headerLength;

        public GzipHeader(byte[] param1, int param2) {
            this.headerBytes = param1;
            this.headerLength = param2;
        }
    }
}
