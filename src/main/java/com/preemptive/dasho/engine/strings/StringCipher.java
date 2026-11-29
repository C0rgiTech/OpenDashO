package com.preemptive.dasho.engine.strings;

public class StringCipher {
    public static String getChars(String param0, int param1, int param2) {
        param2 += -11;
        char[] cArray = param0.toCharArray();
        int v5 = cArray.length;
        char[] v4 = cArray;
        int v3 = 0;
        while (true) {
            if (v3 == v5) {
                return String.valueOf(v4, 0, v5).intern();
            }
            int n = v3++;
            int n2 = v4[n] ^ param2 & 0x5F;
            param2 += param1;
            v4[n] = (char)n2;
        }
    }

    public static int getChars() {
        return 1;
    }
}
