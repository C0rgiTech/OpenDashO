package com.preemptive.dasho.support.text;

public class ReplaceStringDecoder {
    public static String replace(String param0, int param1) {
        param1 += -10;
        char[] cArray = param0.toCharArray();
        int v3 = cArray.length;
        char[] v2 = cArray;
        int v4 = 0;
        while (v4 != v3) {
            int n = v4++;
            int n2 = param1 & 0x5F ^ v2[n];
            param1 += -7;
            v2[n] = (char)n2;
        }
        return String.valueOf(v2, 0, v3).intern();
    }

    public static int replace() {
        return 1;
    }
}
