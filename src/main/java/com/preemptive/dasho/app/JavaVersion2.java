package com.preemptive.dasho.app;

public final class JavaVersion2 {
    private static final int FEATURE_VERSION = JavaVersion2.detectFeatureVersion();

    private static int detectFeatureVersion() {
        String v0 = System.getProperty("java.version");
        return JavaVersion2.parseVersion(v0);
    }

    public static int parseVersion(String param0) {
        int v1 = JavaVersion2.parsePrefixed(param0);
        if (v1 == -1) {
            v1 = JavaVersion2.parsePlain(param0);
        }
        if (v1 != -1) {
            return v1;
        }
        return 6;
    }

    private static int parsePrefixed(String param0) {
        try {
            String[] v1 = param0.split("[._]");
            int v2 = Integer.parseInt(v1[0]);
            if (v2 == 1 && v1.length > 1) {
                return Integer.parseInt(v1[1]);
            }
            return v2;
        }
        catch (NumberFormatException numberFormatException) {
            return -1;
        }
    }

    private static int parsePlain(String param0) {
        try {
            StringBuilder v1 = new StringBuilder();
            int v2 = 0;
            while (true) {
                char v3;
                if (v2 >= param0.length() || !Character.isDigit(v3 = param0.charAt(v2))) {
                    return Integer.parseInt(v1.toString());
                }
                v1.append(v3);
                ++v2;
            }
        }
        catch (NumberFormatException numberFormatException) {
            return -1;
        }
    }

    public static int getFeatureVersion() {
        return FEATURE_VERSION;
    }

    public static boolean isSupported() {
        if (FEATURE_VERSION < 9) return false;
        return true;
    }
}
