package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.io.VersionControlFileFilter;
import java.io.File;
import java.io.FileFilter;

public final class ResourceFileFilter
implements FileFilter {
    private final boolean includeManifest;

    public ResourceFileFilter(boolean param1) {
        this.includeManifest = param1;
    }

    @Override
    public boolean accept(File param1) {
        boolean v2 = VersionControlFileFilter.getInstance().accept(param1);
        if (!v2) return v2;
        v2 = param1.isDirectory();
        if (v2) return v2;
        String v3 = param1.getName().toLowerCase();
        String v4 = param1.getParentFile().getName().toLowerCase();
        if (v4.equals("meta-inf")) {
            if (v3.equals("manifest.mf")) {
                return this.includeManifest;
            }
        } else {
            String v5 = param1.getAbsolutePath().toLowerCase();
            if (v5.contains("meta-inf")) return true;
            if (v3.endsWith(".class")) return false;
            if (v3.endsWith(".jar")) return false;
            if (v3.endsWith(".war")) return false;
            if (v3.endsWith(".ear")) return false;
            return true;
        }
        if (v3.endsWith(".sf")) return false;
        if (v3.endsWith(".dsa")) return false;
        if (v3.endsWith(".rsa")) return false;
        if (v3.endsWith(".ec")) return false;
        if (v3.startsWith("sig-")) {
            return false;
        }
        if (v3.equals("index.list")) return false;
        return true;
    }
}
