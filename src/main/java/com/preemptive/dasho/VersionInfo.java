package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;

public class VersionInfo {
    private final String packageId;
    private final String module;
    private final String release;
    private final String timestamp;
    private final String loaderName;

    public VersionInfo(String param1, String param2, String param3, String param4, String param5) {
        ArgumentAssertions.checkNotNull(param1, "Package identifier");
        this.packageId = param1;
        this.module = param2 != null ? param2 : "UNAVAILABLE";
        this.release = param3 != null ? param3 : "UNAVAILABLE";
        this.timestamp = param4 != null ? param4 : "UNAVAILABLE";
        this.loaderName = param5 != null ? param5 : "UNAVAILABLE";
    }

    public final String getRelease() {
        return this.release;
    }

    public String toString() {
        StringBuilder v1 = new StringBuilder(20 + this.packageId.length() + this.module.length() + this.release.length() + this.timestamp.length() + this.loaderName.length());
        v1.append("VersionInfo(").append(this.packageId).append(':').append(this.module);
        if (!"UNAVAILABLE".equals(this.release)) {
            v1.append(':').append(this.release);
        }
        if (!"UNAVAILABLE".equals(this.timestamp)) {
            v1.append(':').append(this.timestamp);
        }
        v1.append(')');
        if ("UNAVAILABLE".equals(this.loaderName)) return v1.toString();
        v1.append('@').append(this.loaderName);
        return v1.toString();
    }

    public static VersionInfo forPackage(String param0, ClassLoader param1) {
        ArgumentAssertions.checkNotNull(param0, "Package identifier");
        ClassLoader v2 = param1 != null ? param1 : Thread.currentThread().getContextClassLoader();
        Properties v3 = null;
        InputStream v4 = null;
        try {
            v4 = v2.getResourceAsStream(param0.replace('.', '/') + "/" + "version.properties");
            if (v4 != null) {
                Properties v5 = new Properties();
                v5.load(v4);
                v3 = v5;
            }
        } catch (IOException iOException) {
        } finally {
            if (v4 != null) {
                try {
                    v4.close();
                } catch (IOException iOException) {
                }
            }
        }
        if (v3 == null) {
            return null;
        }
        return VersionInfo.fromProperties(param0, v3, v2);
    }

    public static VersionInfo fromProperties(String param0, Map<?, ?> param1, ClassLoader param2) {
        ArgumentAssertions.checkNotNull(param0, "Package identifier");
        String v3 = null;
        String v4 = null;
        String v5 = null;
        if (param1 != null) {
            v3 = (String)param1.get("info.module");
            if (v3 != null && v3.length() < 1) {
                v3 = null;
            }
            if ((v4 = (String)param1.get("info.release")) != null && (v4.length() < 1 || v4.equals("${pom.version}"))) {
                v4 = null;
            }
            if ((v5 = (String)param1.get("info.timestamp")) != null && (v5.length() < 1 || v5.equals("${mvn.timestamp}"))) {
                v5 = null;
            }
        }
        String v6 = null;
        if (param2 == null) return new VersionInfo(param0, v3, v4, v5, v6);
        v6 = param2.toString();
        return new VersionInfo(param0, v3, v4, v5, v6);
    }

    public static String formatVersion(String param0, String param1, Class<?> param2) {
        VersionInfo v3 = VersionInfo.forPackage(param1, param2.getClassLoader());
        String v4 = v3 != null ? v3.getRelease() : "UNAVAILABLE";
        String v5 = System.getProperty("java.version");
        return String.format("%s/%s (Java/%s)", param0, v4, v5);
    }
}

