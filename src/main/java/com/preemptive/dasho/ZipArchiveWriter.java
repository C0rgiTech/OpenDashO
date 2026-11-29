package com.preemptive.dasho;

import com.preemptive.dasho.ArchiveEntryStreamFilter;
import com.preemptive.dasho.FileTreeExtractor;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.ZipEntryFilter;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.Manifest;
import java.util.zip.CRC32;
import java.util.zip.CheckedInputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public class ZipArchiveWriter {
    private final File baseDirectory;
    private ZipOutputStream zipStream;
    private Set<String> writtenEntries = new HashSet<String>();
    private Set<String> directoryEntries = new HashSet<String>();
    private boolean createManifest = true;
    private boolean compressed = true;
    private boolean closed = false;
    private final HashSet pendingEntries = new HashSet();
    private static final long totalSize = new CRC32().getValue();
    private final byte[] buffer = new byte[512];

    public ZipArchiveWriter(File param1) throws IOException {
        this.baseDirectory = param1;
        File v2 = param1.getParentFile();
        if (!v2.exists() && !v2.isDirectory()) {
            v2.mkdirs();
        }
        this.zipStream = new ZipOutputStream(new FileOutputStream(param1, false));
        this.writtenEntries.clear();
        this.directoryEntries.clear();
        this.setCompressed(true);
        this.setLevel(6);
    }

    public final void setCreateManifest(boolean param1) {
        this.createManifest = param1;
    }

    public final void setCompressed(boolean param1) {
        this.compressed = param1;
        this.zipStream.setMethod(param1 ? 8 : 0);
    }

    public final void setLevel(int param1) {
        this.zipStream.setLevel(param1);
    }

    public final void writeManifest(Manifest param1, long param2) throws IOException {
        if (this.zipStream == null) {
            throw new IOException("closed");
        }
        Attributes v4 = param1.getMainAttributes();
        if (!v4.containsKey("Manifest-Version")) {
            v4.putValue("Manifest-Version", "1.0");
        }
        ByteArrayOutputStream v5 = new ByteArrayOutputStream();
        param1.write(v5);
        JarEntry v6 = new JarEntry("META-INF/MANIFEST.MF");
        v6.setTime(param2);
        this.writeEntry(v6, new ByteArrayInputStream(v5.toByteArray()));
    }

    public final void addFile(File param1) throws IOException {
        this.addDirectory(param1, null, null);
    }

    public final Set<String> addDirectory(File param1, FileFilter param2, ArchiveEntryStreamFilter param3) throws IOException {
        this.directoryEntries.clear();
        if (!param1.isDirectory()) {
            throw new IllegalArgumentException();
        }
        this.addTree(param1, param1.getAbsolutePath().length() + 1, param2, param3);
        return new HashSet<String>(this.directoryEntries);
    }

    private final void addTree(File param1, final int param2, final FileFilter param3, final ArchiveEntryStreamFilter param4) throws IOException {
        try {
            param1.listFiles(new FileFilter(){

                @Override
                public boolean accept(File param1) {
                    try {
                        if (param3 != null) {
                            if (!param3.accept(param1)) return false;
                        }
                        if (param1.isDirectory()) {
                            ZipArchiveWriter.this.addTree(param1, param2, param3, param4);
                            return false;
                        }
                        String v2 = param1.getAbsolutePath();
                        ZipEntry v3 = new ZipEntry(v2.substring(param2).replace('\\', '/'));
                        v3.setTime(param1.lastModified());
                        BufferedInputStream v4 = new BufferedInputStream(new FileInputStream(param1), 512);
                        ZipArchiveWriter.this.writeEntry(v3, param4 == null ? v4 : param4.filterEntryStream(v2, v4));
                        return false;
                    }
                    catch (IOException v2) {
                        throw new UndeclaredThrowableException(v2);
                    }
                }
            });
        }
        catch (UndeclaredThrowableException v5) {
            throw (IOException)v5.getCause();
        }
    }

    public final Set<String> addArchive(ZipFile param1, ZipEntryFilter param2, ArchiveEntryStreamFilter param3) throws IOException {
        this.directoryEntries.clear();
        Enumeration<? extends ZipEntry> v4 = param1.entries();
        while (v4.hasMoreElements()) {
            ZipEntry v5 = v4.nextElement();
            if (param2 != null && !param2.accept(v5)) continue;
            String v6 = v5.getName();
            ZipEntry v7 = new ZipEntry(v6);
            v7.setComment(v5.getComment());
            v7.setExtra(v5.getExtra());
            v7.setTime(v5.getTime());
            BufferedInputStream v8 = new BufferedInputStream(param1.getInputStream(v5), 512);
            this.writeEntry(v7, param3 == null ? v8 : param3.filterEntryStream(v6, v8));
        }
        return new HashSet<String>(this.directoryEntries);
    }

    public final void writeFileEntry(ZipEntry param1, File param2) throws IOException {
        this.writeEntry(param1, new BufferedInputStream(new FileInputStream(param2), 512));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public final void writeEntry(ZipEntry param1, InputStream param2) throws IOException {
        try {
            boolean v4;
            boolean v3 = param1.getName().matches(".*\\.jar$");
            boolean bl = v4 = v3 && this.closed;
            if (!this.compressed || v4) {
                try {
                    CRC32 v5 = new CRC32();
                    ByteArrayOutputStream v6 = new ByteArrayOutputStream();
                    FileTreeExtractor.copyStream(new CheckedInputStream(param2, v5), v6);
                    param1.setSize(v6.size());
                    param1.setCompressedSize(v6.size());
                    param1.setCrc(v5.getValue());
                    if (this.isDuplicate(param1)) {
                        this.copyStream(new ByteArrayInputStream(v6.toByteArray()));
                    }
                }
                finally {
                    FileUtils.closeQuietly(param2);
                }
            } else if (this.isDuplicate(param1)) {
                this.copyStream(param2);
            }
        }
        finally {
            this.close();
        }
    }

    private final void copyStream(InputStream param1) throws IOException {
        try {
            int v2 = 0;
            while ((v2 = param1.read(this.buffer)) != -1) {
                this.zipStream.write(this.buffer, 0, v2);
            }
            return;
        }
        finally {
            FileUtils.closeQuietly(param1);
        }
    }

    public final void finish() throws IOException {
        if (this.zipStream != null) {
            try {
                this.zipStream.close();
                this.zipStream = null;
            }
            catch (Throwable v1) {
                this.zipStream = null;
                throw v1;
            }
        }
        this.writtenEntries.clear();
        this.directoryEntries.clear();
    }

    private final void close() {
        try {
            if (this.zipStream != null) {
                this.zipStream.closeEntry();
            }
            return;
        }
        catch (IOException iOException) {
            return;
        }
    }

    private final boolean isDuplicate(ZipEntry param1) throws IOException {
        int v2;
        if (this.writtenEntries.contains(param1.getName())) {
            this.directoryEntries.add(param1.getName());
            return false;
        }
        this.writtenEntries.add(param1.getName());
        if (!this.createManifest && (v2 = param1.getName().lastIndexOf(47)) >= 0) {
            this.addEntryHeader(param1.getName().substring(0, v2), param1.getTime());
        }
        this.zipStream.putNextEntry(param1);
        return true;
    }

    private final void addEntryHeader(String param1, long param2) throws IOException {
        if (!this.pendingEntries.contains(param1)) {
            int v4 = param1.lastIndexOf(47);
            if (v4 >= 0) {
                this.addEntryHeader(param1.substring(0, v4), param2);
            }
        } else {
            return;
        }
        ZipEntry v5 = new ZipEntry(param1 + "/");
        v5.setSize(0L);
        v5.setMethod(0);
        v5.setCrc(totalSize);
        v5.setTime(param2);
        this.zipStream.putNextEntry(v5);
        this.pendingEntries.add(param1);
    }
}

