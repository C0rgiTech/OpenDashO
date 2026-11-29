package com.preemptive.dasho;

import com.preemptive.dasho.ByteCodec;
import com.preemptive.dasho.CharsetUtils;
import com.preemptive.dasho.ParsingMode;
import com.preemptive.dasho.TextCodec;
import java.util.Arrays;
import java.util.Objects;

public abstract class BaseNCodec
implements TextCodec,
ByteCodec {
    public static final ParsingMode DEFAULT_CODEC_POLICY = ParsingMode.LENIENT;
    public static final byte[] CRLF = new byte[]{13, 10};
    @Deprecated
    public final byte PAD_DEFAULT = (byte)61;
    public final byte PAD;
    private final int encodeSize;
    private final int decodeSize;
    public final int lineLength;
    private final int lineSeparator;
    private final ParsingMode codecPolicy;

    private static int compareUnsigned(int param0, int param1) {
        return Integer.compare(param0 + Integer.MIN_VALUE, param1 + Integer.MIN_VALUE);
    }

    private static int toInt(int param0) {
        if (param0 < 0) {
            throw new OutOfMemoryError("Unable to allocate array size: " + ((long)param0 & 0xFFFFFFFFL));
        }
        if (param0 <= 0x7FFFFFF7) return 0x7FFFFFF7;
        int n = param0;
        return n;
    }

    private static byte[] ensureBufferSize(CodecContext param0, int param1) {
        int v2 = param0.buffer.length;
        int v3 = v2 << 1;
        if (BaseNCodec.compareUnsigned(v3, param1) < 0) {
            v3 = param1;
        }
        if (BaseNCodec.compareUnsigned(v3, 0x7FFFFFF7) > 0) {
            v3 = BaseNCodec.toInt(param1);
        }
        byte[] v4 = new byte[v3];
        System.arraycopy(param0.buffer, 0, v4, 0, param0.buffer.length);
        param0.buffer = v4;
        return v4;
    }

    public BaseNCodec(int param1, int param2, int param3, int param4, byte param5, ParsingMode param6) {
        this.encodeSize = param1;
        this.decodeSize = param2;
        boolean v7 = param3 > 0 && param4 > 0;
        this.lineLength = v7 ? param3 / param2 * param2 : 0;
        this.lineSeparator = param4;
        this.PAD = param5;
        this.codecPolicy = Objects.requireNonNull(param6, "codecPolicy");
    }

    public final int getEncodedLength(CodecContext param1) {
        if (param1.buffer == null) return 0;
        int n = param1.currentLinePos - param1.pos;
        return n;
    }

    public boolean containsAlphabetOrPad(byte[] param1) {
        block4: {
            byte v4;
            int v3;
            int v2;
            block3: {
                if (param1 == null) {
                    return false;
                }
                v2 = param1.length;
                v3 = 0;
                if (!true) break block3;
                if (v3 >= v2) return false;
                v4 = param1[v3];
                if (this.PAD == v4) return true;
                if (this.isInAlphabet(v4)) break block4;
            }
            do {
                ++v3;
                if (v3 >= v2) return false;
                v4 = param1[v3];
                if (this.PAD == v4) return true;
            } while (!this.isInAlphabet(v4));
        }
        return true;
    }

    public byte[] encode(byte[] param1) {
        if (param1 != null && param1.length != 0) {
            CodecContext v2 = new CodecContext();
            this.decode(param1, 0, param1.length, v2);
            this.decode(param1, 0, -1, v2);
            byte[] v3 = new byte[v2.currentLinePos];
            this.decodeToBuffer(v3, 0, v3.length, v2);
            return v3;
        }
        return param1;
    }

    public abstract void decode(byte[] var1, int var2, int var3, CodecContext var4);

    public byte[] decodeFromString(String param1) {
        return this.encode(CharsetUtils.toUtf8Bytes(param1));
    }

    public byte[] decodeBytes(byte[] param1) {
        if (param1 == null || param1.length == 0) {
            return param1;
        }
        return this.encodeRange(param1, 0, param1.length);
    }

    public byte[] encodeRange(byte[] param1, int param2, int param3) {
        if (param1 == null || param1.length == 0) {
            return param1;
        }
        CodecContext v4 = new CodecContext();
        this.encodeContext(param1, param2, param3, v4);
        this.encodeContext(param1, param2, -1, v4);
        byte[] v5 = new byte[v4.currentLinePos - v4.pos];
        this.decodeToBuffer(v5, 0, v5.length, v4);
        return v5;
    }

    public abstract void encodeContext(byte[] var1, int var2, int var3, CodecContext var4);

    public byte[] encodeToBuffer(int param1, CodecContext param2) {
        if (param2.buffer == null) {
            param2.buffer = new byte[Math.max(param1, this.getDefaultBufferSize())];
            param2.currentLinePos = 0;
            param2.pos = 0;
            return param2.buffer;
        } else {
            if (param2.currentLinePos + param1 - param2.buffer.length <= 0) return param2.buffer;
            return BaseNCodec.ensureBufferSize(param2, param2.currentLinePos + param1);
        }
    }

    public int getDefaultBufferSize() {
        return 8192;
    }

    public long getEncodedLengthOf(byte[] param1) {
        long v2 = (long)((param1.length + this.encodeSize - 1) / this.encodeSize) * (long)this.decodeSize;
        if (this.lineLength > 0) {
            v2 += (v2 + (long)this.lineLength - 1L) / (long)this.lineLength * (long)this.lineSeparator;
        }
        return v2;
    }

    public abstract boolean isInAlphabet(byte var1);

    public boolean isStrictDecoding() {
        if (this.codecPolicy != ParsingMode.STRICT) return false;
        return true;
    }

    public final int decodeToBuffer(byte[] param1, int param2, int param3, CodecContext param4) {
        if (param4.buffer != null) {
            int v5 = Math.min(this.getEncodedLength(param4), param3);
            System.arraycopy(param4.buffer, param4.pos, param1, param2, v5);
            param4.pos += v5;
            if (param4.pos < param4.currentLinePos) return v5;
            param4.buffer = null;
            return v5;
        }
        if (!param4.eof) return 0;
        return -1;
    }

    public static class CodecContext {
        public int modulus;
        public long bitWorkArea;
        public byte[] buffer;
        public int currentLinePos;
        public int pos;
        public boolean eof;
        public int readPos;
        public int padCount;

        public String toString() {
            return String.format("%s[buffer=%s, currentLinePos=%s, eof=%s, ibitWorkArea=%s, lbitWorkArea=%s, modulus=%s, pos=%s, readPos=%s]", this.getClass().getSimpleName(), Arrays.toString(this.buffer), this.readPos, this.eof, this.modulus, this.bitWorkArea, this.padCount, this.currentLinePos, this.pos);
        }
    }
}

