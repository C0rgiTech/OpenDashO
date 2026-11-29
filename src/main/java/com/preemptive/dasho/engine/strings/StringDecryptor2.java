package com.preemptive.dasho.engine.strings;

public class StringDecryptor2 {
    public static String subSequence(String param0, int param1, int param2) {
        param2 += -7;
        char[] cArray = param0.toCharArray();
        int v4 = cArray.length;
        char[] v5 = cArray;
        int v3 = 0;
        while (v3 != v4) {
            int n = v3++;
            int n2 = v5[n] ^ param2 & 0x5F;
            param2 += param1;
            v5[n] = (char)n2;
        }
        return String.valueOf(v5, 0, v4).intern();
    }

    public static int subSequence() {
        return 1;
    }
}
