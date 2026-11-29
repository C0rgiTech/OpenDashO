package com.preemptive.dasho;

import com.preemptive.dasho.AbstractClassArchive;
import com.preemptive.dasho.ArchiveEntryVisitor;
import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.ClassReferenceImpl;
import com.preemptive.dasho.FileSource;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.VersionControlFileFilter;
import com.preemptive.exception.DashOException;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;

public final class FileSystemArchive
extends AbstractClassArchive {
    private static final VersionControlFileFilter FILE_FILTER = VersionControlFileFilter.getInstance();

    public FileSystemArchive(LogPrintStream param1, ProjectConfig param2, File param3) {
        super(param1, param2, param3);
    }

    public int hashCode() {
        return this.getFile().getPath().hashCode();
    }

    public boolean equals(Object param1) {
        if (this == param1) return true;
        if (!(param1 instanceof FileSystemArchive)) return false;
        if (!((FileSystemArchive)param1).getFile().equals(this.getFile())) return false;
        return true;
    }

    public String toString() {
        return this.getFile().toString();
    }

    @Override
    public final ZipFile getZipFile() {
        return null;
    }

    @Override
    public final void close() {
    }

    @Override
    public char getPathSeparator() {
        return File.separatorChar;
    }

    @Override
    public boolean acceptEntry(ArchiveEntryVisitor param1, boolean param2) throws DashOException {
        File v3 = this.getFile();
        return this.visitDirectory(param1, v3.getPath().length() + 1, v3, param2);
    }

    private final boolean visitDirectory(ArchiveEntryVisitor param1, int param2, File param3, boolean param4) throws DashOException {
        boolean v5 = false;
        File[] v6 = param3.listFiles();
        if (v6 == null) {
            throw new DashOException("Error reading file list for " + param3.getPath());
        }
        for (File v9 : v6) {
            if (!FileSystemArchive.FILE_FILTER.accept(v9)) continue;
            if (v9.isDirectory()) {
                v5 |= this.visitDirectory(param1, param2, v9, param4);
                continue;
            }
            String v10 = v9.getPath().substring(param2);
            if (!this.isClassEntryName(v10)) continue;
            v5 |= this.acceptEntry(param1, new FileSource(v10, v9), param4);
        }
        return v5;
    }

    @Override
    public final InputStream openEntry(String param1) throws IOException {
        File v2 = this.resolveEntryFile(param1);
        if (v2 == null) return null;
        try {
            return new BufferedInputStream(new FileInputStream(v2), 512);
        }
        catch (IOException v3) {
            throw new IOException("Error opening file: " + v2.getPath(), v3);
        }
    }

    private final File resolveEntryFile(String param1) {
        File v2 = new File(this.getFile(), this.getEntryPath(param1));
        if (!v2.exists()) return null;
        File file = v2;
        return file;
    }

    @Override
    public void collectEntries(Map<ClassName, List<ClassName>> param1, Map<ClassName, ClassReferenceImpl> param2) throws DashOException {
        this.acceptEntries(new AbstractClassArchive.AnnotationCollector(this, param1, param2, this.configuration));
    }
}

