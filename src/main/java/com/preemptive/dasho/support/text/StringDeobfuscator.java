package com.preemptive.dasho.support.text;

public class StringDeobfuscator {
    public static String decode(int param0, String param1) {
        char[] cArray = param1.toCharArray();
        int v4 = cArray.length;
        char[] v3 = cArray;
        int v2 = 0;
        while (v2 != v4) {
            int n = v2++;
            int n2 = v3[n] ^ param0 & 0x5F;
            ++param0;
            v3[n] = (char)n2;
        }
        return String.valueOf(v3, 0, v4).intern();
    }
}
