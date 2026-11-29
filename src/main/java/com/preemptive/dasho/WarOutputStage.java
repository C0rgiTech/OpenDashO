package com.preemptive.dasho;

import com.preemptive.dasho.ClassMemberRegistry;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.DashoCommandRuntime;
import com.preemptive.dasho.FileUtilities;
import com.preemptive.dasho.InvalidInputException;
import com.preemptive.dasho.JarExtractor;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.Messages;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.ReportGenerator;
import com.preemptive.dasho.TaskProgressReporter;
import com.preemptive.dasho.TransformationStep;
import com.preemptive.dasho.UnsupportedFormatException;
import com.preemptive.dasho.WarArchive;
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

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void execute() throws IOException, DashOException {
        File v2;
        block7: {
            Throwable v122;
            TaskProgressReporter.reportError(Messages.OUTPUT_MERGED_JAR);
            this.warArchive = new WarArchive(new File(this.config.getProjectBackupFile().getAbsolutePath()), new ClassMemberRegistry(), false);
            this.warArchive.readEntries();
            String v1 = this.warArchive.getClassesPrefix();
            v2 = null;
            try {
                Attributes.Name name;
                v2 = this.getOutputFile();
                File v3 = new File(v2 + "/" + v1);
                DashoCommandRuntime.analyzeReportFile(v3, this.sourceRoot);
                this.deleteFile(v3);
                this.setWarFile(v2);
                this.setArchiveFile(v2);
                this.copyRecursive(v2, false, Boolean.FALSE);
                String v4 = this.config.getProject().getDefaultEncoding() + "/META-INF/MANIFEST.MF";
                FileInputStream v5 = new FileInputStream(v4);
                Manifest v6 = new Manifest(v5);
                Attributes v7 = v6.getMainAttributes();
                  v7.put(new Attributes.Name("Class-Path"), "*");
                ProcessBuilder v8 = new ProcessBuilder(new String[0]);
                v8.command("jar", "cmf0", "META-INF/MANIFEST.MF", this.warFile.getAbsolutePath(), ".");
                v8.directory(v2);
                Process v9 = v8.start();
                int v10 = v9.waitFor();
                String v11 = WarOutputStage.readText(v9.getErrorStream());
                if (v11 != null && v10 > 0) {
                    this.log.printMessage(new UnsupportedFormatException("Error repacking war. error=" + v11));
                }
                if (this.config.isMavenProject()) {
                    WarOutputStage warOutputStage = this;
                    warOutputStage.isDirectory(warOutputStage.warFile);
                }
                if (this.config.isKeepPublicApiEnabled()) {
                    WarOutputStage warOutputStage = this;
                    warOutputStage.copyFile(warOutputStage.warFile);
                }
                v5.close();
            }
            catch (InterruptedException v3) {
                try {
                    v3.printStackTrace();
                    break block7;
                }
                catch (Throwable v122x) {}
            }
            this.isJarFile(v2);
            return;
        }
        this.isJarFile(v2);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static String readText(InputStream param0) throws IOException {
        Throwable v42;
        BufferedReader v2;
        block3: {
            StringBuilder v1 = new StringBuilder();
            v2 = null;
            try {
                v2 = new BufferedReader(new InputStreamReader(param0));
                String v3 = null;
                while ((v3 = v2.readLine()) != null) {
                    v1.append(v3 + System.getProperty("line.separator"));
                }
            }
            catch (Throwable v42x) {
                v42 = v42x;
                break block3;
            }
            v2.close();
            return v1.toString();
        }
        v2.close();
if (v42 instanceof IOException) {
   throw (IOException)v42;
}
throw new RuntimeException(v42);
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
            String v7 = v5.getAbsolutePath();
            if (!v7.contains("/.unwar/")) continue;
            String v8 = v7.replaceAll(".*\\.unwar/", "");
            v8 = v8.replace(v6, "");
            String v9 = v2 + "/" + v8;
            File v10 = new File(v9);
            FileUtilities.renameFile(v5, v10);
        }
    }
}

