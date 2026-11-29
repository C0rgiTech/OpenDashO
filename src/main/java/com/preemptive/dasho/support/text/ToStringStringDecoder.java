package com.preemptive.dasho.support.text;

public class ToStringStringDecoder {
    public static String toString(int param0, String param1) {
        param0 += 6;
        char[] cArray = param1.toCharArray();
        int v3 = cArray.length;
        char[] v4 = cArray;
        int v2 = 0;
        while (v2 != v3) {
            int n = v2++;
            int n2 = v4[n] ^ param0 & 0x5F;
            param0 += -1;
            v4[n] = (char)n2;
        }
        return String.valueOf(v4, 0, v3).intern();
    }

    public static int getSeed() {
        return 1;
    }
}
