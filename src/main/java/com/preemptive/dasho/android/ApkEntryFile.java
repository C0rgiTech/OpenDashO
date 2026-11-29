package com.preemptive.dasho.android;

import com.preemptive.dasho.support.io.AbstractClassArchive;
import com.preemptive.dasho.android.dex.instructions.AndroidToolRunner;
import com.preemptive.dasho.support.io.ArchiveEntryVisitor;
import com.preemptive.dasho.support.io.ArchiveReader;
import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.bytecode.model.ClassReferenceImpl;
import com.preemptive.dasho.project.rules.ConfigurationLoader;
import com.preemptive.dasho.support.collections.CredentialPair;
import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.support.io.DashoInstallation;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.app.PlatformUtils;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.exception.DashOException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;

public class ApkEntryFile
extends AbstractClassArchive {
    private ArchiveReader LOG;
    private File apkFile;
    private final AndroidToolRunner decodedManifest;

    public ApkEntryFile(LogPrintStream param1, ProjectConfig param2, File param3) throws DashOException {
        super(param1, param2, param3);
        String[] v5;
        this.decodedManifest = new AndroidToolRunner(PlatformUtils.getInstance(), param2, param1, DashoInstallation.getInstance());
        this.apkFile = this.decodedManifest.getParentDirectory(param3);
        File v4 = this.decodedManifest.getOutputDirectory();
        if (v4 != null && v4.exists()) {
            param2.addSourceFile(v4);
        }
        if ((v5 = this.decodedManifest.listNames(param3)).length > 0) {
            for (String v8 : v5) {
                param1.printMessage(new UnsupportedFormatException("Embedded APK: " + v8 + " was not processed. Please see the User Guide for more information."));
            }
        }
        this.LOG = new ArchiveReader(param1, param2, this.apkFile);
    }

    @Override
    public final ZipFile getZipFile() {
        return this.LOG.getZipFile();
    }

    @Override
    public final char getPathSeparator() {
        return this.LOG.getPathSeparator();
    }

    @Override
    public final void close() throws IOException {
        this.LOG.close();
    }

    @Override
    public boolean acceptEntry(ArchiveEntryVisitor param1, boolean param2) throws DashOException {
        return this.LOG.acceptEntry(param1, param2);
    }

    @Override
    public final InputStream openEntry(String param1) throws IOException {
        return this.LOG.openEntry(param1);
    }

    @Override
    public void collectEntries(Map<ClassName, List<ClassName>> param1, Map<ClassName, ClassReferenceImpl> param2) throws DashOException {
        this.acceptEntries(new AbstractClassArchive.AnnotationCollector(this, param1, param2, this.configuration));
    }

    public int hashCode() {
        return this.apkFile.getName().hashCode();
    }

    public boolean equals(Object param1) {
        if (this == param1) return true;
        if (!(param1 instanceof ApkEntryFile)) return false;
        if (!((ApkEntryFile)param1).apkFile.getName().equals(this.apkFile.getName())) return false;
        return true;
    }

    public String toString() {
        return this.getFile().getName();
    }

    public File resolveOutput(File param1, File param2) throws IOException, DashOException {
        File v4;
        FileUtils.deleteQuietly(this.apkFile);
        File v3 = this.decodedManifest.getSdkDirectory();
        if (v3 == null) {
            v3 = FileUtils.createTempDirectory("dasho_apk");
            v3.deleteOnExit();
        }
        this.decodedManifest.copyDirectory(this.getFile(), param1, v3);
        this.decodedManifest.runZipalign(new File(param1, "classes.dex"), param2, this.decodedManifest.getProjectConfig());
        if (!"true".equalsIgnoreCase(this.configuration.getProperty("${SKIP_APK_MANIFEST:-}"))) {
            v4 = new File(param1, "AndroidManifest.xml");
            if (!v4.exists()) {
                throw new DashOException("Cannot find decoded AndroidManifest.xml");
            }
            DashoCommandRuntime.copyFile(v4, v4);
        }
        if (!TaskProgressReporter.isLicensed()) return v3;
        v4 = new File(param1, "apktool.yml");
        if (!v4.exists()) return v3;
        CredentialPair v5 = new ConfigurationLoader(v4).load();
        if (v5 == null) return v3;
        TaskProgressReporter.reportError(new AndroidSdkVersionsMessage(v5.getUserName(), v5.getPassword()));
        return v3;
    }
}
