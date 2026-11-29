package com.preemptive.dasho;

import com.preemptive.dasho.ZipEntryFilter;
import java.util.zip.ZipEntry;

public final class ArtifactEntryFilter
implements ZipEntryFilter {
    private final boolean includeManifest;

    public ArtifactEntryFilter(boolean param1) {
        this.includeManifest = param1;
    }

    @Override
    public boolean accept(ZipEntry param1) {
        if (param1.isDirectory()) {
            return false;
        }
        String v2 = param1.getName().toLowerCase();
        if (v2.equals("meta-inf/manifest.mf")) {
            return this.includeManifest;
        }
        if (v2.startsWith("meta-inf/")) {
            if (v2.endsWith(".sf")) return false;
            if (v2.endsWith(".dsa")) return false;
            if (v2.endsWith(".rsa")) {
                return false;
            }
        }
        if (v2.equals("meta-inf/index.list")) {
            return false;
        }
        if (v2.equals("module-info.class")) {
            return true;
        }
        if (!v2.endsWith(".class")) return true;
        return false;
    }
}

