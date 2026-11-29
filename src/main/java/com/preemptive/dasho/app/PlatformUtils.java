package com.preemptive.dasho.app;

import com.preemptive.dasho.support.http.HostResolver;
import com.preemptive.dasho.support.logging.LogFormatterFactory;
import com.preemptive.dasho.support.text.StringUtils;

public class PlatformUtils
implements Platform {
    private static final String OS_NAME_PROPERTY = "os.name";
    private static final String WINDOWS_TOKEN = "windows";
    private static final String MAC_OS_TOKEN = "mac os x";
    private static Boolean windowsCache;
    private static Boolean macOsCache;
    private static Platform instance;
    private HostResolver helperFactory;

    private PlatformUtils() {
    }

    public static synchronized Platform getInstance() {
        if (instance == null) {
            instance = new PlatformUtils();
        }
        return instance;
    }

    @Override
    public boolean isWindows() {
        if (windowsCache == null) {
            String v1 = System.getProperty("os.name");
            windowsCache = v1 != null && v1.toLowerCase().contains("windows");
        }
        return windowsCache;
    }

    @Override
    public boolean isMacOs() {
        if (macOsCache != null) return macOsCache;
        String v1 = System.getProperty("os.name");
        macOsCache = v1 != null && v1.toLowerCase().startsWith("mac os x");
        return macOsCache;
    }

    @Override
    public String getNativePath(String param1) {
        String string;
        try {
            string = StringUtils.reverse(System.getenv(param1));
        }
        catch (Throwable throwable) {
            return null;
        }
        return string;
    }

    @Override
    public String resolvePath(String param1) {
        String string;
        try {
            string = StringUtils.reverse(System.getProperty(param1));
        }
        catch (Throwable throwable) {
            return null;
        }
        return string;
    }

    @Override
    public String getLibraryName(String param1) {
        String v2 = this.resolvePath(param1);
        if (v2 != null) {
            return v2;
        }
        return this.getNativePath(param1);
    }

    @Override
    public String getAbsolutePath(String param1) {
        String string;
        try {
            string = System.getenv(param1);
        }
        catch (SecurityException securityException) {
            return null;
        }
        return string;
    }

    @Override
    public HostResolver getLineSeparator() {
        if (this.helperFactory == null) {
            this.helperFactory = new LogFormatterFactory(this).createFormatter();
        }
        return this.helperFactory;
    }
}
