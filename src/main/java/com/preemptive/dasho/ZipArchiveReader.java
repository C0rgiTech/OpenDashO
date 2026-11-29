package com.preemptive.dasho;

import com.preemptive.dasho.AbstractClassArchive;
import com.preemptive.dasho.ArchiveEntryVisitor;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.ClassReferenceImpl;
import com.preemptive.dasho.ExtensionFileFilter;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.JmodSource;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.StringUtils;
import com.preemptive.exception.DashOException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;

public class ZipArchiveReader
extends AbstractClassArchive {
    public List<JmodSource> archiveEntries = new ArrayList<JmodSource>();

    public ZipArchiveReader(LogPrintStream param1, ProjectConfig param2, File param3, File[] param4) throws DashOException {
        super(param1, param2, param3);
        if (param4 == null) {
            param4 = FileUtils.nullSafe(param3.listFiles(ExtensionFileFilter.JMOD_FILTER));
        }
        int v5 = param4.length;
        int v6 = 0;
        while (true) {
            if (v6 >= v5) {
                Collections.sort(this.archiveEntries);
                return;
            }
            File v7 = param4[v6];
            this.archiveEntries.add(new JmodSource(param1, param2, v7));
            ++v6;
        }
    }

    @Override
    public final ZipFile getZipFile() {
        return null;
    }

    @Override
    public final char getPathSeparator() {
        return File.separatorChar;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Lifted jumps to return sites
     */
    @Override
    public final void close() throws IOException {
        IOException v1 = null;
        Iterator<JmodSource> v2 = this.archiveEntries.iterator();
        while (true) {
            if (!v2.hasNext()) {
                if (v1 == null) return;
                throw v1;
            }
            JmodSource v3 = v2.next();
            {
                v3.close();
                continue;
            }
        }
    }

    @Override
    public boolean acceptEntry(ArchiveEntryVisitor param1, boolean param2) throws DashOException {
        JmodSource v4;
        Iterator<JmodSource> v3 = this.archiveEntries.iterator();
        do {
            if (v3.hasNext()) continue;
            return false;
        } while (!(v4 = v3.next()).acceptEntry(param1, param2));
        return true;
    }

    @Override
    public final InputStream openEntry(String param1) throws IOException {
        JmodSource v3;
        Iterator<JmodSource> v2 = this.archiveEntries.iterator();
        do {
            if (v2.hasNext()) continue;
            return null;
        } while (!(v3 = v2.next()).containsResource(param1));
        return v3.openEntry(param1);
    }

    @Override
    public void collectEntries(Map<ClassName, List<ClassName>> param1, Map<ClassName, ClassReferenceImpl> param2) throws DashOException {
        Iterator<JmodSource> v3 = this.archiveEntries.iterator();
        while (v3.hasNext()) {
            JmodSource v4 = v3.next();
            v4.collectEntries(param1, param2);
        }
        return;
    }

    public String toString() {
        int v1 = this.archiveEntries.size();
        if (v1 == 0) {
            return this.getFile().toString();
        }
        return StringUtils.joinIterable(this.archiveEntries, "\n\t");
    }
}

