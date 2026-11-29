package com.preemptive.dasho.support.text;

public class StringDecoder {
    public static String substring(int param0, int param1, String param2) {
        param0 += -2;
        char[] cArray = param2.toCharArray();
        int v4 = cArray.length;
        char[] v5 = cArray;
        int v3 = 0;
        while (v3 != v4) {
            int n = v3++;
            int n2 = v5[n] ^ param0 & 0x5F;
            param0 += param1;
            v5[n] = (char)n2;
        }
        return String.valueOf(v5, 0, v4).intern();
    }

    public static int substring() {
        return 1;
    }
}
