package com.preemptive.dasho.engine.strings;

public class StringDecryptor {
    public static String concat(String param0, int param1) {
        param1 += -4;
        char[] cArray = param0.toCharArray();
        int v2 = cArray.length;
        char[] v4 = cArray;
        int v3 = 0;
        while (v3 != v2) {
            int n = v3++;
            int n2 = param1 & 0x5F ^ v4[n];
            param1 += -13;
            v4[n] = (char)n2;
        }
        return String.valueOf(v4, 0, v2).intern();
    }

    public static int concat() {
        return 1;
    }
}
