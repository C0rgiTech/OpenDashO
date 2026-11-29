package com.preemptive.dasho.android;

import com.preemptive.dasho.support.io.AbstractClassArchive;
import com.preemptive.dasho.android.dex.instructions.AndroidToolRunner;
import com.preemptive.dasho.support.io.ArchiveEntryVisitor;
import com.preemptive.dasho.support.io.ArchiveReader;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.ClassReferenceImpl;
import com.preemptive.dasho.support.io.DashoInstallation;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.exception.DashOException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;

public class AabEntryFile
extends AbstractClassArchive {
    private final ArchiveReader bundleDirectory;
    private File dexDirectory;
    private final AndroidToolRunner baseModule;

    public AabEntryFile(LogPrintStream param1, ProjectConfig param2, File param3) throws DashOException {
        super(param1, param2, param3);
        this.baseModule = new AndroidToolRunner(PlatformUtils.getInstance(), param2, param1, DashoInstallation.getInstance());
        this.dexDirectory = this.baseModule.getParentDirectory(param3);
        File v4 = this.baseModule.getOutputDirectory();
        if (v4 != null && v4.exists()) {
            param2.addSourceFile(v4);
        }
        this.bundleDirectory = new ArchiveReader(param1, param2, this.dexDirectory);
    }

    @Override
    public final ZipFile getZipFile() {
        return this.bundleDirectory.getZipFile();
    }

    @Override
    public final char getPathSeparator() {
        return this.bundleDirectory.getPathSeparator();
    }

    @Override
    public final void close() throws IOException {
        this.bundleDirectory.close();
        FileUtils.deleteQuietly(this.dexDirectory);
    }

    @Override
    public boolean acceptEntry(ArchiveEntryVisitor param1, boolean param2) throws DashOException {
        return this.bundleDirectory.acceptEntry(param1, param2);
    }

    @Override
    public final InputStream openEntry(String param1) throws IOException {
        return this.bundleDirectory.openEntry(param1);
    }

    @Override
    public void collectEntries(Map<ClassName, List<ClassName>> param1, Map<ClassName, ClassReferenceImpl> param2) throws DashOException {
        this.bundleDirectory.acceptEntry(new AbstractClassArchive.AnnotationCollector(this, param1, param2, this.configuration), false);
    }

    public int hashCode() {
        return this.dexDirectory.getName().hashCode();
    }

    public boolean equals(Object param1) {
        if (this == param1) return true;
        if (!(param1 instanceof AabEntryFile)) return false;
        if (!((AabEntryFile)param1).dexDirectory.getName().equals(this.dexDirectory.getName())) return false;
        return true;
    }

    public String toString() {
        return this.getFile().getName();
    }

    public void extractBundle(File param1, File param2) throws IOException, DashOException {
        File v3 = this.configuration.getLogFile();
        if (v3 == null) {
            throw new DashOException("Extracted AAB directory not initialized");
        }
        File v4 = new File(v3, "base");
        if (!v4.exists()) {
            throw new DashOException("Invalid AAB: base/ module not found");
        }
        File v5 = new File(v4, "dex");
        if (v5.exists() || v5.mkdirs()) {
            this.baseModule.runZipalign(new File(v5, "classes.dex"), param2, this.baseModule.getProjectConfig());
            return;
        }
        throw new DashOException("Unable to create dex directory in AAB");
    }
}
