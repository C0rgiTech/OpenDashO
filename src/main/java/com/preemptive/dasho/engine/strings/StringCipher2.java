package com.preemptive.dasho.engine.strings;

public class StringCipher2 {
    public static String insert(String param0, int param1, int param2) {
        param1 += 10;
        char[] cArray = param0.toCharArray();
        int v3 = cArray.length;
        char[] v4 = cArray;
        int v5 = 0;
        while (v5 != v3) {
            int n = v5++;
            int n2 = v4[n] ^ param1 & 0x5F;
            param1 += param2;
            v4[n] = (char)n2;
        }
        return String.valueOf(v4, 0, v3).intern();
    }

    public static int insert() {
        return 1;
    }
}
