package com.preemptive.dasho.support.io;

import com.preemptive.dasho.bytecode.analysis.ClassMemberRegistry;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.engine.DashoCommandRuntime;
import com.preemptive.dasho.support.logging.InvalidInputException;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.support.logging.ReportGenerator;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.dasho.engine.TransformationStep;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.exception.DashOException;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.jar.Attributes;
import java.util.jar.Manifest;

public final class WarOutputStage
extends TransformationStep {
    private final File warFile;
    private WarArchive warArchive;

    public WarOutputStage(LogPrintStream param1, ClassRepository param2, ProjectConfig param3, ReportGenerator param4) {
        super(param1, param2, param3, param4);
        File v5 = param3.getProjectDirectory();
        if (v5 == null) {
            v5 = this.resolveFile("dashoed.war");
            param1.printMessage(new InvalidInputException("No destination specified, using " + v5.getPath()));
        }
        this.warFile = v5;
        if (!(param3.isProjectModified() || param3.isRenamingEnabled() || param3.isSignedJar())) {
            param1.printMessage(new UnsupportedFormatException("Jar output requires merge : merge=false ignored"));
        }
        if (!param3.isProjectModified()) return;
        if (param3.isRenamingEnabled()) {
            param1.printMessage(new UnsupportedFormatException("Ignoring output config 'merge=\"true\"' as it cannot be used for WAR outputs"));
        }
        if (param3.isControlFlowEnabled()) return;
        param1.printMessage(new UnsupportedFormatException("Ignoring output config 'autocopy=\"false\"' as non-class files are always copied for WAR outputs"));
    }

    @Override
    public final void execute() throws IOException, DashOException {
        TaskProgressReporter.reportError(Messages.OUTPUT_MERGED_JAR);
        this.warArchive = new WarArchive(this.config.getProjectBackupFile(), new ClassMemberRegistry(), false);
        this.warArchive.readEntries();
        File staging = this.getOutputFile();
        try {
            File classes = new File(staging, this.warArchive.getClassesPrefix());
            DashoCommandRuntime.analyzeReportFile(classes, this.sourceRoot);
            this.deleteFile(classes);
            this.setWarFile(staging);
            this.setArchiveFile(staging);
            this.copyRecursive(staging, false, Boolean.FALSE);
            FileUtils.createParentDirectories(this.warFile);
            java.nio.file.Path root = staging.toPath();
            try (java.util.jar.JarOutputStream out = new java.util.jar.JarOutputStream(java.nio.file.Files.newOutputStream(this.warFile.toPath()));
                 java.util.stream.Stream<java.nio.file.Path> paths = java.nio.file.Files.walk(root)) {
                for (java.nio.file.Path path : paths.filter(java.nio.file.Files::isRegularFile).sorted().toList()) {
                    String name = root.relativize(path).toString().replace('\\', '/');
                    out.putNextEntry(new java.util.jar.JarEntry(name));
                    java.nio.file.Files.copy(path, out);
                    out.closeEntry();
                }
            }
            if (this.config.isMavenProject()) { this.isDirectory(this.warFile); }
            if (this.config.isKeepPublicApiEnabled()) { this.copyFile(this.warFile); }
        } finally {
            this.isJarFile(staging);
        }
    }

    private final void setWarFile(File param1) throws IOException {
        String v2 = this.warArchive.getClassesPrefix();
        JarExtractor.extractEntry(new File(this.config.getProjectBackupFile().getAbsolutePath()), param1.getAbsolutePath(), v2);
    }

    private final void setArchiveFile(File param1) throws DashOException, IOException {
        String v2 = param1.getAbsolutePath();
        List<File> v3 = this.config.getModifiedEntries();
        int v4 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v4;
            }
            if (v4 >= v3.size()) {
                return;
            }
            File v5 = v3.get(v4);
            if (v5.isDirectory()) continue;
            String v6 = v5.getName();
            String v7 = v5.getAbsolutePath().replace('\\', '/');
            if (!v7.contains("/.unwar/")) continue;
            String v8 = v7.replaceAll(".*\\.unwar/", "");
            v8 = v8.replace(v6, "");
            String v9 = v2 + "/" + v8;
            File v10 = new File(v9);
            FileUtilities.renameFile(v5, v10);
        }
    }
}
