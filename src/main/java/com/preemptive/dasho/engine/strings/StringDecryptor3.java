package com.preemptive.dasho.engine.strings;

public class StringDecryptor3 {
    public static String decrypt(String param0, int param1) {
        char[] cArray = param0.toCharArray();
        int v3 = cArray.length;
        char[] v2 = cArray;
        int v4 = 0;
        while (v4 != v3) {
            int n = v4++;
            int n2 = v2[n] ^ param1 & 0x5F;
            ++param1;
            v2[n] = (char)n2;
        }
        return String.valueOf(v2, 0, v3).intern();
    }
}
