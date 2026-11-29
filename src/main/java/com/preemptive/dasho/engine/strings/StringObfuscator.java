package com.preemptive.dasho.engine.strings;

public class StringObfuscator {
    public static String valueOf(int param0, int param1, String param2) {
        param0 += 2;
        char[] cArray = param2.toCharArray();
        int v3 = cArray.length;
        char[] v5 = cArray;
        int v4 = 0;
        while (true) {
            if (v4 == v3) {
                return String.valueOf(v5, 0, v3).intern();
            }
            int n = v4++;
            int n2 = param0 & 0x5F ^ v5[n];
            param0 += param1;
            v5[n] = (char)n2;
        }
    }

    public static int valueOf() {
        return 1;
    }
}
