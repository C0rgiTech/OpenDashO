package com.preemptive.dasho.app.analytics;

public final class OsInfo {
    private static final String osName = "os.name";
    private static final String osVersion = "os.version";
    private static final String osArch;
    private static final String lineSeparator;
    private static final String tempDirectory;
    private static Boolean windowsCache;
    private static Boolean macCache;

    public static boolean isWindows() {
        if (windowsCache == null) {
            String v0 = System.getProperty("os.name");
            windowsCache = v0 == null || v0.toLowerCase().indexOf("windows") == -1 ? Boolean.FALSE : Boolean.TRUE;
        }
        return windowsCache;
    }

    public static boolean isMacOsX() {
        if (macCache != null) {
            return macCache;
        }
        String v0 = System.getProperty("os.name");
        if (v0 != null && v0.toLowerCase().startsWith("mac os x")) {
            macCache = Boolean.TRUE;
            return macCache;
        }
        macCache = Boolean.FALSE;
        return macCache;
    }

    public static String normalizeOsName(String param0) {
        String v1 = null;
        try {
            v1 = System.getenv(param0);
            if (v1 == null) return v1;
            if ((v1 = v1.trim()).length() != 0) return v1;
            return null;
        }
        catch (Throwable throwable) {
            return v1;
        }
    }

    static {
        lineSeparator = "windows";
        tempDirectory = "mac os x";
        osArch = "5.";
    }
}
