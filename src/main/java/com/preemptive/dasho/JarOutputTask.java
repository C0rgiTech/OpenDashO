package com.preemptive.dasho;

import com.preemptive.dasho.AbstractClassArchive;
import com.preemptive.dasho.ArchiveRepository;
import com.preemptive.dasho.ArtifactEntryFilter;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.DashoCommandRuntime;
import com.preemptive.dasho.FileSystemArchive;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.InvalidInputException;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.ManifestRewriter;
import com.preemptive.dasho.Messages;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.ReportGenerator;
import com.preemptive.dasho.ResourceFileFilter;
import com.preemptive.dasho.SeverityMessage;
import com.preemptive.dasho.TaskProgressReporter;
import com.preemptive.dasho.TransformationStep;
import com.preemptive.dasho.UnsupportedFormatException;
import com.preemptive.dasho.ZipArchiveWriter;
import com.preemptive.dasho.ZipEntryFilter;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.zip.ZipFile;

public final class JarOutputTask
extends TransformationStep {
    private final File jarFile;

    public JarOutputTask(LogPrintStream logPrintStream, ClassRepository classRepository, ProjectConfig projectConfig, ReportGenerator reportGenerator) {
        super(logPrintStream, classRepository, projectConfig, reportGenerator);
        File file = projectConfig.getJarFile();
        if (file == null) {
            file = this.resolveFile("dashoed.jar");
            logPrintStream.printMessage((SeverityMessage)new InvalidInputException("No destination specified, using " + file.getPath()));
        }
        this.jarFile = file;
        if (!(projectConfig.isProjectModified() || projectConfig.isRenamingEnabled() || projectConfig.isSignedJar())) {
            logPrintStream.printMessage((SeverityMessage)new UnsupportedFormatException("Jar output requires merge : merge=false ignored"));
        }
        if (!projectConfig.isProjectModified() && !projectConfig.isSignedJar()) {
            return;
        }
        if (!projectConfig.isRenamingEnabled()) {
            return;
        }
        if (projectConfig.isControlFlowEnabled()) {
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public final void execute() throws IOException, DashOException {
        ZipArchiveWriter zipArchiveWriter = null;
        TaskProgressReporter.reportError((Messages)Messages.OUTPUT_MERGED_JAR);
        File file = this.getOutputFile();
        Map map;
        try {
            map = DashoCommandRuntime.analyzeReportFile((File)file, (ReportGenerator)this.sourceRoot);
        }
        catch (RuntimeException runtimeException) {
            /* NOTE(deobf): the analysis mapping only feeds the report; a failure here must not keep
               this task from writing the obfuscated jar. */
            runtimeException.printStackTrace(System.err);
            this.log.printMessage(new UnsupportedFormatException("Skipping analysis report: " + runtimeException));
            map = new java.util.HashMap();
        }
        boolean bl = JarOutputTask.isVersionedEntry(map);
        this.deleteFile(file);
        this.copyRecursive(file, false, Boolean.FALSE);
        JarOutputTask jarOutputTask = this;
        jarOutputTask.copyRecursive(jarOutputTask.jarFile, false, Boolean.TRUE);
        try {
            zipArchiveWriter = this.openJar(this.jarFile, this.config.isChecksEnabled(), this.config.isMakeSyntheticEnabled(), this.config.getOptimizationLevel());
            File file2 = this.config.getSourceDirectory();
            if (file2 != null) {
                if (FileUtils.isClassFile((File)file2)) {
                    this.writeJarEntry(file2, zipArchiveWriter, bl);
                } else {
                    this.writeEntries(file2, zipArchiveWriter, bl);
                }
            } else if (!this.config.isControlFlowEnabled() || !this.copyManifest(zipArchiveWriter, bl)) {
                this.writeManifest(zipArchiveWriter, bl);
            }
            zipArchiveWriter.addFile(file);
            if (this.config.isControlFlowEnabled()) {
                this.copyEntries(zipArchiveWriter);
            }
        }
        finally {
            if (zipArchiveWriter != null) {
                try {
                    zipArchiveWriter.finish();
                }
                catch (IOException iOException) {}
            }
        }
        if (this.config.isMavenProject()) {
            jarOutputTask.isDirectory(jarOutputTask.jarFile);
        }
        if (this.config.isKeepPublicApiEnabled()) {
            jarOutputTask.copyFile(jarOutputTask.jarFile);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private final boolean copyManifest(ZipArchiveWriter zipArchiveWriter, boolean bl) {
        ArchiveRepository archiveRepository = DashoCommandRuntime.classRepository.getInputOptions();
        AbstractClassArchive abstractClassArchive = archiveRepository.addArchive(this.config.getSecondaryReportFile(), this.config);
        for (AbstractClassArchive abstractClassArchive2 : archiveRepository) {
            Object object = null;
            if (abstractClassArchive2 == abstractClassArchive) continue;
            File file = abstractClassArchive2.getFile();
            if (abstractClassArchive2 instanceof FileSystemArchive) {
                object = new File(file, "META-INF/MANIFEST.MF");
                if (!((File)object).exists()) continue;
                try {
                    zipArchiveWriter.writeManifest(new ManifestRewriter(this.classPool, this.log).readManifestWithMultiRelease((InputStream)new BufferedInputStream(new FileInputStream((File)object), 512), bl), ((File)object).lastModified());
                }
                catch (IOException iOException) {
                    throw new DashOError("Error copying manifest from " + String.valueOf(file), (Throwable)iOException);
                }
                this.log.printMessage((SeverityMessage)new InvalidInputException("Copied manifest from " + String.valueOf(file)));
                return true;
            }
            boolean copied;
            try {
                object = new JarFile(file, false);
                Manifest manifest = ((JarFile)object).getManifest();
                copied = manifest != null;
                if (copied) {
                    zipArchiveWriter.writeManifest(new ManifestRewriter(this.classPool, this.log).rewriteManifestWithMultiRelease(manifest, bl), System.currentTimeMillis());
                }
            }
            catch (IOException iOException) {
                throw new DashOError("Error copying manifest from " + String.valueOf(file), (Throwable)iOException);
            }
            finally {
                if (object instanceof ZipFile) {
                    try {
                        ((ZipFile)object).close();
                    }
                    catch (IOException iOException) {
                    }
                }
            }
            if (!copied) continue;
            this.log.printMessage((SeverityMessage)new InvalidInputException("Copied manifest from " + String.valueOf(file)));
            return true;
        }
        return false;
    }

    private static boolean isVersionedEntry(Map<ClassInfo, String> map) {
        for (String string : map.values()) {
            if (!string.startsWith("META-INF" + File.separator + "versions" + File.separator)) continue;
            return true;
        }
        return false;
    }

    private final void copyEntries(ZipArchiveWriter zipArchiveWriter) {
        ArchiveRepository archiveRepository = DashoCommandRuntime.classRepository.getInputOptions();
        AbstractClassArchive abstractClassArchive = archiveRepository.addArchive(this.config.getSecondaryReportFile(), this.config);
        for (AbstractClassArchive abstractClassArchive2 : archiveRepository) {
            if (abstractClassArchive2 == abstractClassArchive) continue;
            File file = abstractClassArchive2.getFile();
            Set set = null;
            try {
                set = abstractClassArchive2 instanceof FileSystemArchive ? zipArchiveWriter.addDirectory(file, (FileFilter)new ResourceFileFilter(false), this.fileVisitor) : zipArchiveWriter.addArchive(abstractClassArchive2.getZipFile(), (ZipEntryFilter)new ArtifactEntryFilter(false), this.fileVisitor);
            }
            catch (IOException iOException) {
                throw new DashOError("Error copying files from " + String.valueOf(file), (Throwable)iOException);
            }
            this.skipDuplicateEntries(set, abstractClassArchive2);
        }
    }

    private final void skipDuplicateEntries(Set<String> set, AbstractClassArchive abstractClassArchive) {
        for (String string : set) {
            this.log.printMessage((SeverityMessage)new UnsupportedFormatException("Skipped duplicate entry '" + string + "' from " + abstractClassArchive.getFile().getName()));
        }
    }
}
