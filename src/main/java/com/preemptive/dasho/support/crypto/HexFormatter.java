package com.preemptive.dasho.support.crypto;

public final class HexFormatter {
    public static String toHex8(int param0) {
        char[] v1 = new char[8];
        int v2 = 0;
        while (v2 < 8) {
            v1[7 - v2] = Character.forDigit(param0 & 0xF, 16);
            param0 >>= 4;
            ++v2;
        }
        return new String(v1);
    }

    public static String toHex2(int param0) {
        char[] v1 = new char[2];
        int v2 = 0;
        while (v2 < 2) {
            v1[1 - v2] = Character.forDigit(param0 & 0xF, 16);
            param0 >>= 4;
            ++v2;
        }
        return new String(v1);
    }
}
