package com.preemptive.dasho.support.io;

import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.ClassReferenceImpl;
import com.preemptive.dasho.engine.DashOClassPool;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.exception.DashOException;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

public class ArchiveReader
extends AbstractClassArchive {
    private final ZipFile zipFile;
    private final String manifest;

    public ArchiveReader(LogPrintStream param1, ProjectConfig param2, File param3) throws DashOException {
        super(param1, param2, param3);
        try {
            this.manifest = this.readMainClass(this.getFile());
            this.zipFile = new ZipFile(this.getFile());
            return;
        }
        catch (ZipException v4) {
            throw new DashOException(param3.getPath() + " is not a valid archive (" + v4.getMessage() + ")", v4);
        }
        catch (IOException v4) {
            throw new DashOException(param3.getPath() + " could not be read (" + v4.getMessage() + ")", v4);
        }
    }

    public int hashCode() {
        return this.zipFile.getName().hashCode();
    }

    public boolean equals(Object param1) {
        if (this == param1) return true;
        if (!(param1 instanceof ArchiveReader)) return false;
        if (!((ArchiveReader)param1).zipFile.getName().equals(this.zipFile.getName())) return false;
        return true;
    }

    public String toString() {
        return this.zipFile.getName();
    }

    @Override
    public final ZipFile getZipFile() {
        return this.zipFile;
    }

    @Override
    public final void close() throws IOException {
        this.zipFile.close();
    }

    @Override
    public Manifest getManifest() {
        try (JarFile v1 = new JarFile(this.zipFile.getName(), false)) {
            return v1.getManifest();
        }
        catch (IOException iOException) {
            return null;
        }
    }

    public String getMainClass() {
        String v1 = null;
        Manifest v2 = this.getManifest();
        if (v2 == null) return v1;
        Attributes v3 = v2.getMainAttributes();
        String v4 = v3.getValue("Main-Class");
        if (v4 == null) return null;
        String string = DashOClassPool.toResourceName(v4);
        return string;
    }

    private final String readMainClass(File param1) {
        if (!FileUtils.hasFileNameExtension(param1, ".war")) {
            return null;
        }
        String v2 = "WEB-INF/classes/";
        try (JarFile v3 = new JarFile(param1, false)) {
            Manifest v5 = v3.getManifest();
            if (v5 != null) {
                Attributes v6 = v5.getMainAttributes();
                if (v6.getValue("Spring-Boot-Classes") != null) {
                    v2 = v6.getValue("Spring-Boot-Classes");
                }
            }
            return v2;
        }
        catch (IOException iOException) {
            return null;
        }
    }

    @Override
    public char getPathSeparator() {
        return '/';
    }

    @Override
    public boolean acceptEntry(ArchiveEntryVisitor param1, boolean param2) throws DashOException {
        boolean v3 = false;
        Enumeration<? extends ZipEntry> v4 = this.zipFile.entries();
        try {
            while (v4.hasMoreElements()) {
                ZipEntry v5 = v4.nextElement();
                String v6;
                if (v5.isDirectory() || !this.isClassEntryName(v6 = v5.getName()) || this.manifest != null && (!this.isClassEntryName(v6) || !v6.toLowerCase(Locale.ROOT).startsWith(this.manifest.toLowerCase(Locale.ROOT)))) continue;
                v3 |= this.acceptEntry(param1, this.createSource(this.zipFile, v5, v6), param2);
            }
        }
        catch (IllegalArgumentException v5) {
            throw new DashOException("Error processing: " + this.zipFile.getName(), v5);
        }
        return v3;
    }

    public ClassFileSource createSource(ZipFile param1, ZipEntry param2, String param3) {
        String name = this.manifest != null && param3.startsWith(this.manifest)
            ? param3.substring(this.manifest.length()) : param3;
        return new ZipArchiveEntry(name, param1, param2);
    }

    @Override
    public final InputStream openEntry(String param1) throws IOException {
        try {
            ZipEntry v2 = this.findEntry(param1);
            return v2 != null ? new BufferedInputStream(this.zipFile.getInputStream(v2), 512) : null;
        }
        catch (ZipException v2) {
            throw new IOException("Invalid archive: " + this, v2);
        }
        catch (IOException v2) {
            throw new IOException("Error reading archive: " + this, v2);
        }
    }

    @Override
    public String getEntryPath(String name) {
        String path = super.getEntryPath(name);
        return this.manifest == null || path.startsWith(this.manifest) ? path : this.manifest + path;
    }

    private final ZipEntry findEntry(String param1) {
        return this.zipFile.getEntry(this.getEntryPath(param1));
    }

    @Override
    public void collectEntries(Map<ClassName, List<ClassName>> param1, Map<ClassName, ClassReferenceImpl> param2) throws DashOException {
        this.acceptEntries(new AbstractClassArchive.AnnotationCollector(this, param1, param2, this.configuration));
    }

    public boolean containsResource(String param1) {
        if (this.findEntry(param1) == null) return false;
        return true;
    }
}
