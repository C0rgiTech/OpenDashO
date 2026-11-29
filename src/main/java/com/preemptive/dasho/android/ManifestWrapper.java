package com.preemptive.dasho.android;

import com.preemptive.dasho.support.io.AbstractClassArchive;
import com.preemptive.dasho.support.io.ArchiveReader;
import com.preemptive.dasho.engine.DashOClassPool;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.jar.Manifest;

public class ManifestWrapper {
    private Manifest manifest;
    private final ArrayList<String> classPathEntries = new ArrayList();

    public ManifestWrapper(DashOClassPool param1) {
        Iterator<AbstractClassArchive> v2 = param1.getInputOptions().iterator();
        while (v2.hasNext()) {
            String v5;
            AbstractClassArchive v3 = v2.next();
            if (!(v3 instanceof ArchiveReader)) continue;
            ArchiveReader v4 = (ArchiveReader)v3;
            if (this.manifest == null) {
                this.manifest = v4.getManifest();
            }
            if ((v5 = v4.getMainClass()) == null || !param1.hasClass(v5 = DashOClassPool.toResourceName(v5))) continue;
            this.classPathEntries.add(v5);
        }
        return;
    }

    public final boolean isEmpty() {
        if (this.classPathEntries.isEmpty()) return false;
        return true;
    }

    public final List<String> getClassPathEntries() {
        return Collections.unmodifiableList(this.classPathEntries);
    }
}
