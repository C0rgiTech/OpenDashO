package com.preemptive.dasho.project.rules;

public class PathSuffixMatcher {
    public static String endsWith(int param0, int param1, String param2) {
        param1 += 13;
        char[] cArray = param2.toCharArray();
        int v3 = cArray.length;
        char[] v4 = cArray;
        int v5 = 0;
        while (true) {
            if (v5 == v3) {
                return String.valueOf(v4, 0, v3).intern();
            }
            int n = v5++;
            int n2 = v4[n] ^ param1 & 0x5F;
            param1 += param0;
            v4[n] = (char)n2;
        }
    }

    public static String onsite(String param0) {
        StringBuilder v1 = new StringBuilder();
        int v2 = 0;
        int v3 = param0.length();
        while (true) {
            char v4;
            block4: {
                block3: {
                    block2: {
                        if (v2 >= v3) break block2;
                        v4 = param0.charAt(v2);
                        if (v4 < 'a' || v4 > 'z') break block3;
                        v4 = (char)((v4 - 97 + 3 + 26) % 26 + 97);
                        break block4;
                    }
                    return v1.toString();
                }
                if (v4 >= 'A' && v4 <= 'Z') {
                    v4 = (char)((v4 - 65 + 3 + 26) % 26 + 65);
                }
            }
            v1.append(v4);
            ++v2;
        }
    }

    public static int endsWith() {
        return 1;
    }
}
