package com.preemptive.dasho.support.text;

public class StartsWithStringDecoder {
    public static String startsWith(int param0, String param1) {
        param0 += -6;
        char[] cArray = param1.toCharArray();
        int v3 = cArray.length;
        char[] v2 = cArray;
        int v4 = 0;
        while (v4 != v3) {
            int n = v4++;
            int n2 = param0 & 0x5F ^ v2[n];
            param0 += -9;
            v2[n] = (char)n2;
        }
        return String.valueOf(v2, 0, v3).intern();
    }

    public static int startsWith() {
        return 1;
    }
}
