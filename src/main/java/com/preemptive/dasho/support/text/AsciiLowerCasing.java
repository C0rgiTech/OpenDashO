package com.preemptive.dasho.support.text;

public class AsciiLowerCasing {
    private static boolean isUpper(char param0) {
        return param0 >= 'A' && param0 <= 'Z';
    }

    public static String toLowerCase(String param0) {
        if (param0 == null) {
            return null;
        }
        int v1 = 0;
        int v2 = param0.length();
        while (true) {
            if (v2 <= 0 || AsciiLowerCasing.isUpper(param0.charAt(v1))) {
                if (v2 <= 0) {
                    return param0;
                }
                StringBuilder v3 = new StringBuilder(param0.length());
                v3.append(param0, 0, v1);
                while (true) {
                    if (v2 <= 0) {
                        return v3.toString();
                    }
                    char v4 = param0.charAt(v1);
                    if (AsciiLowerCasing.isUpper(v4)) {
                        v3.append((char)(v4 + 32));
                    } else {
                        v3.append(v4);
                    }
                    ++v1;
                    v2 += -1;
                }
            }
            ++v1;
            v2 += -1;
        }
    }
}
