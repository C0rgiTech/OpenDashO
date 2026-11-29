package com.preemptive.dasho.support.text;

public class CharsetEncoder {
    private static final String charsetName;
    private static char[] charBuffer;
    private static byte[] byteBuffer;

    public static byte[] encode(char[] param0) {
        return CharsetEncoder.encodeRange(param0, 0, param0.length);
    }

    public static byte[] encodeRange(char[] param0, int param1, int param2) {
        if (param2 % 4 != 0) {
            throw new IllegalArgumentException("Length of Base64 encoded input string is not a multiple of 4.");
        }
        while (param2 > 0 && param0[param1 + param2 - 1] == '=') {
            param2 += -1;
        }
        int v3 = param2 * 3 / 4;
        byte[] v4 = new byte[v3];
        int v5 = param1;
        int v6 = param1 + param2;
        int v7 = 0;
        boolean bl = true;
        while (true) {
            int v18 = 0;
            if (!bl || (bl = false) || !true) {
                if (v7 < v3) {
                    v4[v7++] = (byte)v18;
                }
            }
            if (v5 >= v6) return v4;
            char v8 = param0[v5++];
            char v9 = param0[v5++];
            int v10 = v5 < v6 ? param0[v5++] : 65;
            int v11 = v5 < v6 ? param0[v5++] : 65;
            if (v8 > '\u007f') throw new IllegalArgumentException("Illegal character in Base64 encoded data.");
            if (v9 > '\u007f') throw new IllegalArgumentException("Illegal character in Base64 encoded data.");
            if (v10 > 127) throw new IllegalArgumentException("Illegal character in Base64 encoded data.");
            if (v11 > 127) {
                throw new IllegalArgumentException("Illegal character in Base64 encoded data.");
            }
            byte v12 = byteBuffer[v8];
            byte v13 = byteBuffer[v9];
            byte v14 = byteBuffer[v10];
            byte v15 = byteBuffer[v11];
            if (v12 < 0) throw new IllegalArgumentException("Illegal character in Base64 encoded data.");
            if (v13 < 0) throw new IllegalArgumentException("Illegal character in Base64 encoded data.");
            if (v14 < 0) throw new IllegalArgumentException("Illegal character in Base64 encoded data.");
            if (v15 < 0) {
                throw new IllegalArgumentException("Illegal character in Base64 encoded data.");
            }
            int v16 = v12 << 2 | v13 >>> 4;
            int v17 = (v13 & 0xF) << 4 | v14 >>> 2;
            v18 = (v14 & 3) << 6 | v15;
            v4[v7++] = (byte)v16;
            if (v7 >= v3) continue;
            v4[v7++] = (byte)v17;
        }
    }

    static {
        int v1;
        charsetName = System.getProperty("line.separator");
        charBuffer = new char[64];
        int v0 = 0;
        for (v1 = 65; v1 <= 90; v1 = (int)((char)(v1 + 1))) {
            CharsetEncoder.charBuffer[v0++] = (char)v1;
        }
        for (v1 = 97; v1 <= 122; v1 = (int)((char)(v1 + 1))) {
            CharsetEncoder.charBuffer[v0++] = (char)v1;
        }
        for (v1 = 48; v1 <= 57; v1 = (int)((char)(v1 + 1))) {
            CharsetEncoder.charBuffer[v0++] = (char)v1;
        }
        CharsetEncoder.charBuffer[v0++] = 43;
        CharsetEncoder.charBuffer[v0++] = 47;
        byteBuffer = new byte[128];
        for (v0 = 0; v0 < byteBuffer.length; ++v0) {
            CharsetEncoder.byteBuffer[v0] = -1;
        }
        v0 = 0;
        while (v0 < 64) {
            CharsetEncoder.byteBuffer[CharsetEncoder.charBuffer[v0]] = (byte)v0;
            ++v0;
        }
    }
}
