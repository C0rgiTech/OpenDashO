package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.collections.DiskCache;
import com.preemptive.dasho.app.analytics.MetricsCollector;
import java.io.File;

public final class OfflineResourceDirectory
extends DiskCache {
    private static final String directoryProperty = System.getProperty("user.home");
    private static final String defaultDirectoryName;

    public OfflineResourceDirectory(String param1, MetricsCollector param2) {
        super(param2);
        this.setName(param1);
    }

    public File getOfflineDirectory() {
        if (defaultDirectoryName != null && defaultDirectoryName.length() > 0) {
            return this.getRelativeFile(new File(defaultDirectoryName));
        }
        if (directoryProperty == null) return null;
        if (directoryProperty.length() == 0) {
            return null;
        }
        File v1 = new File(directoryProperty);
        if (v1.isDirectory()) return this.getRelativeFile(new File(v1, defaultDirectoryName));
        return null;
    }

    static {
        String v0 = System.getProperty("dasho_offline_ri_dir");
        if (v0 == null) {
            try {
                v0 = System.getenv("dasho_offline_ri_dir");
            }
            catch (SecurityException securityException) {}
        }
        defaultDirectoryName = v0;
    }
}
