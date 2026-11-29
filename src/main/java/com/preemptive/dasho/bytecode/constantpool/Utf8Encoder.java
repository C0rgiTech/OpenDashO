package com.preemptive.dasho.bytecode.constantpool;

import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import com.preemptive.dasho.support.reflect.TypeNameHelper;
import java.io.IOException;

public abstract class Utf8Encoder {
    public static final Logger state = ResourceLoader.getLogger(Utf8Encoder.class);
    public static final byte[] codePoint = new byte[]{-17, -65, -67};
    public final Appendable byteIndex;
    public int pendingBytes = 0;
    private static final byte[] encodingName = new byte[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 9, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 8, 8, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 10, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 4, 3, 3, 11, 6, 6, 6, 5, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8};
    private static final byte[] output = new byte[]{0, 12, 24, 36, 60, 96, 84, 12, 12, 12, 48, 72, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12, 0, 12, 12, 12, 12, 12, 0, 12, 0, 12, 12, 12, 24, 12, 12, 12, 12, 12, 24, 12, 24, 12, 12, 12, 12, 12, 12, 12, 12, 12, 24, 12, 12, 12, 12, 12, 24, 12, 12, 12, 12, 12, 12, 12, 24, 12, 12, 12, 12, 12, 12, 12, 12, 12, 36, 12, 36, 12, 12, 12, 36, 12, 12, 12, 12, 12, 36, 12, 36, 12, 12, 12, 36, 12, 12, 12, 12, 12, 12, 12, 12, 12, 12};
    private int appendable;

    public Utf8Encoder(Appendable param1) {
        this.byteIndex = param1;
    }

    public void reset() {
        this.pendingBytes = 0;
    }

    private final void flush() throws IOException {
        if (this.pendingBytes != 0) {
            this.byteIndex.append('\ufffd');
            int v1 = this.pendingBytes;
            this.pendingBytes = 0;
            throw new InvalidUtf8Exception("char appended in state " + v1);
        }
    }

    public void writeChar(char param1) {
        try {
            this.flush();
            this.byteIndex.append(param1);
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeString(String param1) {
        try {
            this.flush();
            this.byteIndex.append(param1);
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeSubstring(String param1, int param2, int param3) {
        try {
            this.flush();
            this.byteIndex.append(param1, param2, param2 + param3);
        }
        catch (IOException v4) {
            throw new RuntimeException(v4);
        }
    }

    public void writeByte(byte param1) {
        try {
            this.writeAscii(param1);
            return;
        }
        catch (IOException v2) {
            throw new RuntimeException(v2);
        }
    }

    public void writeBytes(byte[] param1, int param2, int param3) {
        try {
            int v4 = param2 + param3;
            int v5 = param2;
            while (v5 < v4) {
                this.writeAscii(param1[v5]);
                ++v5;
            }
            return;
        }
        catch (IOException v4) {
            throw new RuntimeException(v4);
        }
    }

    public void writeAscii(byte param1) throws IOException {
        if (param1 > 0 && this.pendingBytes == 0) {
            this.byteIndex.append((char)(param1 & 0xFF));
            return;
        }
        int v2 = param1 & 0xFF;
        byte v3 = encodingName[v2];
        this.appendable = this.pendingBytes == 0 ? 255 >> v3 & v2 : v2 & 0x3F | this.appendable << 6;
        int v4 = output[this.pendingBytes + v3];
        switch (v4) {
            default: {
                this.pendingBytes = v4;
                return;
            }
            case 0: {
                this.pendingBytes = v4;
                if (this.appendable < 55296) {
                    this.byteIndex.append((char)this.appendable);
                    return;
                }
                char[] v5 = Character.toChars(this.appendable);
                int v6 = v5.length;
                int v7 = 0;
                while (v7 < v6) {
                    char v8 = v5[v7];
                    this.byteIndex.append(v8);
                    ++v7;
                }
                return;
            }
            case 12:
        }
        String v5 = "byte " + TypeNameHelper.toHexString(param1) + " in state " + this.pendingBytes / 12;
        this.appendable = 0;
        this.pendingBytes = 0;
        this.byteIndex.append('\ufffd');
        throw new InvalidUtf8Exception(v5);
    }

    public boolean isComplete() {
        if (this.pendingBytes != 0) return false;
        return true;
    }

    public void startSequence() {
        if (this.isComplete()) return;
        this.appendable = 0;
        this.pendingBytes = 0;
        try {
            this.byteIndex.append('\ufffd');
            throw new InvalidUtf8Exception("incomplete UTF8 sequence");
        }
        catch (IOException v1) {
            throw new RuntimeException(v1);
        }
    }

    public String getEncodingName() {
        if (this.isComplete()) return this.byteIndex.toString();
        this.appendable = 0;
        this.pendingBytes = 0;
        try {
            this.byteIndex.append('\ufffd');
        }
        catch (IOException v1) {
            throw new RuntimeException(v1);
        }
        InvalidUtf8Exception v1 = new InvalidUtf8Exception("incomplete UTF8 sequence");
        state.debug2(v1.toString(), new Object[0]);
        state.debugThrowable(v1);
        return this.byteIndex.toString();
    }

    public static class InvalidUtf8Exception
    extends IllegalArgumentException {
        public InvalidUtf8Exception(String param1) {
            super("Not valid UTF8! " + param1);
        }
    }
}
