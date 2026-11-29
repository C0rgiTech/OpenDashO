package com.preemptive.dasho.support.crypto;

import com.preemptive.dasho.support.text.ByteCodec;
import com.preemptive.dasho.support.text.TextCodec;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class HexEncoder
implements TextCodec,
ByteCodec {
    public static final Charset UTF_8 = StandardCharsets.UTF_8;
    private static final char[] LOWER_DIGITS = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
    private static final char[] UPPER_DIGITS = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
    private final Charset charset = UTF_8;

    public static char[] encodeChars(byte[] param0, boolean param1) {
        char[] cArray;
        if (param1) {
            cArray = LOWER_DIGITS;
            return HexEncoder.encodeChars(param0, cArray);
        }
        cArray = UPPER_DIGITS;
        return HexEncoder.encodeChars(param0, cArray);
    }

    public static char[] encodeChars(byte[] param0, char[] param1) {
        int v2 = param0.length;
        char[] v3 = new char[v2 << 1];
        HexEncoder.encodeRange(param0, 0, param0.length, param1, v3, 0);
        return v3;
    }

    private static void encodeRange(byte[] param0, int param1, int param2, char[] param3, char[] param4, int param5) {
        int v6 = param1;
        int v7 = param5;
        while (v6 < param1 + param2) {
            param4[v7++] = param3[(0xF0 & param0[v6]) >>> 4];
            param4[v7++] = param3[0xF & param0[v6]];
            ++v6;
        }
        return;
    }

    public static String encode(byte[] param0, boolean param1) {
        return new String(HexEncoder.encodeChars(param0, param1));
    }

    public String toString() {
        return super.toString() + "[charsetName=" + this.charset + "]";
    }
}
