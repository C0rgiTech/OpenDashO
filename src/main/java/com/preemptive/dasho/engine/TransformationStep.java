package com.preemptive.dasho.engine;

import com.preemptive.dasho.android.AabObfuscationTask;
import com.preemptive.dasho.support.io.AbstractClassArchive;
import com.preemptive.dasho.android.ApkProtectionStep;
import com.preemptive.dasho.project.rules.ArchiveEntryStreamFilter;
import com.preemptive.dasho.project.rules.ArtifactEntryFilter;
import com.preemptive.dasho.engine.rename.ClassNamePathEncoder;
import com.preemptive.dasho.bytecode.model.ClassReferenceImpl;
import com.preemptive.dasho.support.io.DestinationWriter;
import com.preemptive.dasho.support.io.FileTreeExtractor;
import com.preemptive.dasho.support.io.FileUtilities;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.io.JarOutputTask;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.android.ManifestRewriter;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.bytecode.asm.ModuleInfoScanner;
import com.preemptive.dasho.support.io.NonClassFileFilter;
import com.preemptive.dasho.project.rules.PathMapConfig;
import com.preemptive.dasho.support.io.PathMappingProcessor;
import com.preemptive.dasho.support.io.DirectoryOutputTask;
import com.preemptive.dasho.engine.watermark.PreMarkTool;
import com.preemptive.dasho.app.ProcessRunner;
import com.preemptive.dasho.project.model.Project;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.support.logging.ReportGenerator;
import com.preemptive.dasho.project.rules.ResourceFileFilter;
import com.preemptive.dasho.support.io.ResourceLoader2;
import com.preemptive.dasho.support.text.StringUtils;
import com.preemptive.dasho.support.text.TextCodec2;
import com.preemptive.dasho.support.logging.UnsupportedFormatException;
import com.preemptive.dasho.support.io.WarOutputStage;
import com.preemptive.dasho.support.io.ZipArchiveWriter;
import com.preemptive.dasho.dox.model.CopyType;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public abstract class TransformationStep {
    public final LogPrintStream log;
    public final ClassRepository classPool;
    public final ProjectConfig config;
    public final ReportGenerator sourceRoot;
    public final ArchiveEntryStreamFilter fileVisitor;

    public static TransformationStep create(LogPrintStream param0, ClassRepository param1, ProjectConfig param2, ReportGenerator param3, DashOClassPool param4) throws IOException {
        PathMapConfig v5 = param2.getPathMapConfig();
        if (v5 != null) {
            return new PathMappingProcessor(param0, param1, param2, param3, v5, param4);
        }
        if (param2.getResourceDirectory() != null) {
            return new ApkProtectionStep(param0, param1, param2, param3, param4);
        }
        if (param2.getTempDirectory() != null) {
            return new AabObfuscationTask(param0, param1, param2, param3, param4);
        }
        if (param2.getProjectDirectory() != null) return new WarOutputStage(param0, param1, param2, param3);
        if (param2.isSignedJar()) {
            return new WarOutputStage(param0, param1, param2, param3);
        }
        if (param2.getJarFile() != null) {
            return new JarOutputTask(param0, param1, param2, param3);
        }
        boolean v6 = param2.isRenamingEnabled();
        if (param2.getLibraryDirectory() == null) {
            if (!v6) return new DestinationWriter(param0, param1, param2, param3, param4);
            return new JarOutputTask(param0, param1, param2, param3);
        }
        if (!v6) return new DestinationWriter(param0, param1, param2, param3, param4);
        return new DirectoryOutputTask(param0, param1, param2, param3);
    }

    public TransformationStep(LogPrintStream param1, ClassRepository param2, ProjectConfig param3, ReportGenerator param4) {
        this.log = param1;
        this.classPool = param2;
        this.config = param3;
        this.sourceRoot = param4;
        this.fileVisitor = new ResourceLoader2(param1, param2);
    }

    public abstract void execute() throws IOException, DashOException;

    public File getOutputFile() throws IOException {
        File v1 = FileUtils.createTempDirectory("dasho");
        if (this.log.isVerboseEnabled()) {
            this.log.print("Using ");
            this.log.print(v1.getPath());
            this.log.println(" for temporary files");
        }
        return v1;
    }

    public File resolveFile(String param1) {
        return FileUtils.getFileOrNull(this.config.getProjectFile(), param1);
    }

    public boolean isJarFile(File param1) {
        if (param1 != null && param1.exists()) {
            if (param1.isDirectory()) {
                param1.listFiles(new FileFilter(){

                    @Override
                    public boolean accept(File param1) {
                        if (param1.isDirectory()) {
                            TransformationStep.this.isJarFile(param1);
                            return false;
                        }
                        param1.delete();
                        return false;
                    }
                });
            }
            return param1.delete();
        }
        return false;
    }

    public void deleteFile(File param1) throws DashOException {
        if (!this.config.isResourceShrinkingEnabled()) return;
        try {
            this.deleteDirectory(param1);
            return;
        }
        catch (Exception v2) {
            throw new DashOException("Preverifier error: Please check preverifier path and classpaths", v2);
        }
    }

    private final void deleteDirectory(File param1) throws DashOException {
        TaskProgressReporter.reportError(Messages.PREVERIFY);
        TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.PREVERIFIER);
        File v2 = null;
        try {
            v2 = FileUtils.createTempDirectory("prvr");
            List<String> v3 = new ArrayList<String>();
            List<File> v4 = this.config.getModifiedEntries();
            if (!v4.isEmpty()) {
                v3.add("-classpath");
                StringBuilder v5 = new StringBuilder();
                for (File v7 : v4) {
                    if (v5.length() != 0) {
                        v5.append(File.pathSeparator);
                    }
                    v5.append(v7.getPath());
                }
                v3.add(v5.toString());
            }
            v3.add("-d");
            v3.add(v2.getAbsolutePath());
            if (this.log.isVerboseEnabled()) {
                v3.add("-verbose");
            }
            if (this.log.isEnabled()) {
                v3.add("-verify-verbose");
            }
            if (this.config.isAndroidProject()) {
                v3.add("-nofinalize");
            }
            if (this.config.isGradleProject()) {
                v3.add("-nonative");
            }
            if (this.config.isSpringProject()) {
                v3.add("-nofp");
            }
            v3.add(param1.getAbsolutePath());
            ProcessRunner v17 = new ProcessRunner(this.config.getCheckFileName());
            v17.setVerbose(this.log.isEnabled() || this.log.isVerboseEnabled());
            v17.setStdout(this.log);
            v17.setStderr(this.log);
            int v18;
            try {
                v18 = v17.runCommand(v3.toArray(new String[v3.size()])).waitFor();
            }
            catch (Exception v14) {
                throw new DashOException("Error running preverifier", v14);
            }
            v17.waitForCompletion();
            if (v18 != 0) {
                throw new DashOException("Preverifier returned " + v18);
            }
            try {
                FileTreeExtractor.copyTree(v2, param1, new FileFilter(){
                    @Override
                    public boolean accept(File param1) {
                        return param1.isDirectory() || param1.getName().toLowerCase().endsWith(".class");
                    }
                }, null);
            }
            catch (IOException v13) {
                throw new DashOException("Error copying preverified files", v13);
            }
        }
        catch (IOException v15) {
            throw new DashOException("Error creating directory for preverified files", v15);
        }
        finally {
            this.isJarFile(v2);
        }
        TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.PREVERIFIER);
    }

    public boolean isDirectory(File param1) throws DashOException {
        TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.SIGNING);
        TaskProgressReporter.reportError(Messages.SIGNING);
        String v2 = this.config.getAndroidSdkPath();
        if (v2 == null) {
            throw new DashOError("No signing tool configured. Please configure jarsigner or apksigner as the signing tool.");
        }
        String v3 = v2.toLowerCase();
        boolean v4 = v3.contains("jarsigner");
        boolean v5 = v3.contains("apksigner");
        if (!v4 && !v5) {
            if (param1.getName().toLowerCase().endsWith(".aab")) {
                throw new DashOError("AAB files must be signed with jarsigner. Unsupported signing tool: " + v2 + ". Please configure jarsigner as the signing tool for " + param1.getName());
            }
            throw new DashOError("Unsupported signing tool: " + v2 + ". Only jarsigner and apksigner are supported for signing " + param1.getName());
        }
        String v6 = param1.getName().toLowerCase();
        boolean v7 = v6.endsWith(".aab");
        boolean v8 = v6.endsWith(".apk");
        ProcessRunner v9 = new ProcessRunner(v2);
        List<String> v10 = new ArrayList<String>();
        String v11 = param1.getPath();
        String v12 = this.config.getJdkPath();
        if (StringUtils.isNumeric(v12)) {
            TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.SIGNING);
            throw new DashOError("Unable to sign output " + v11 + " - keystore password missing");
        }
        String v13 = this.config.getKeyStorePath();
        if (StringUtils.isNumeric(v13)) {
            TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.SIGNING);
            throw new DashOError("Unable to sign output " + v11 + " - key alias missing");
        }
        this.log.print("Signing File ");
        this.log.println(v11);
        if (v7 && !v4) {
            throw new DashOError(".aab files must be signed with jarsigner. Please configure jarsigner as the signing tool for AAB outputs.");
        }
        if (v8 && !v4 && !v5) {
            throw new DashOError(".apk files must be signed with apksigner or jarsigner. Please configure a valid signing tool.");
        }
        if (!v7 && !v8 && !v4) {
            throw new DashOError("Only jarsigner is supported for non-APK/AAB files.");
        }
        if (v4) {
            if (this.log.isVerboseEnabled()) {
                v10.add("-verbose");
            }
            String v14 = this.config.getAndroidSdkName();
            if (!StringUtils.isNumeric(v14)) {
                v10.add("-keystore");
                v10.add(v14);
            }
            v14 = this.config.getJdkName();
            if (!StringUtils.isNumeric(v14)) {
                v10.add("-storetype");
                v10.add(v14);
            }
            boolean v15 = Boolean.parseBoolean(this.config.getProperty(Project.SIGN_WITH_PLAINTEXT_PASSWORDS_PROPERTY));
            String v16 = this.config.getKeyStoreAlias();
            if (StringUtils.isNumeric(v16)) {
                v16 = v12;
            }
            if (v15) {
                v10.add("-storepass");
                v10.add(v12);
                v10.add("-keypass");
                v10.add(v16);
            }
            else {
                v10.add("-storepass:env");
                v9.setEnvironmentVariable("DashO_storePass", v12);
                v10.add("DashO_storePass");
                v10.add("-keypass:env");
                v9.setEnvironmentVariable("DashO_keyPass", v16);
                v10.add("DashO_keyPass");
            }
            String v17 = this.config.getKeyStorePassword();
            if (!StringUtils.isNumeric(v17)) {
                v10.add("-sigFile");
                v10.add(v17);
            }
            if (this.config.isKeyStoreConfigured()) {
                v10.add("-internalsf");
            }
            if (this.config.isZipAligned()) {
                v10.add("-sectionsonly");
            }
            String v18 = this.config.getApkName();
            if (v18 != null && !v18.trim().isEmpty()) {
                for (String v22 : v18.split("\\s")) {
                    v10.add(v22);
                }
            }
            v10.add(param1.getAbsolutePath());
            v10.add(v13);
        }
        else if (v5) {
            v10.add("sign");
            if (this.log.isVerboseEnabled()) {
                v10.add("--verbose");
            }
            String v25 = this.config.getAndroidSdkName();
            if (!StringUtils.isNumeric(v25)) {
                v10.add("--ks");
                v10.add(v25);
            }
            v25 = this.config.getJdkName();
            if (!StringUtils.isNumeric(v25)) {
                v10.add("--ks-type");
                v10.add(v25);
            }
            boolean v28 = Boolean.parseBoolean(this.config.getProperty(Project.SIGN_WITH_PLAINTEXT_PASSWORDS_PROPERTY));
            String v29 = this.config.getKeyStoreAlias();
            if (StringUtils.isNumeric(v29)) {
                v29 = v12;
            }
            if (v28) {
                v10.add("--ks-pass");
                v10.add("pass:" + v12);
                v10.add("--key-pass");
                v10.add("pass:" + v29);
            }
            else {
                v10.add("--ks-pass");
                v9.setEnvironmentVariable("DashO_storePass", v12);
                v10.add("env:DashO_storePass");
                v10.add("--key-pass");
                v9.setEnvironmentVariable("DashO_keyPass", v29);
                v10.add("env:DashO_keyPass");
            }
            v10.add("-ks-key-alias");
            v10.add(v13);
            String v30 = this.config.getKeyStorePassword();
            if (!StringUtils.isNumeric(v30)) {
                v10.add("--v1-signer-name");
                v10.add(v30);
            }
            String v31 = this.config.getApkName();
            if (v31 != null && !v31.trim().isEmpty()) {
                for (String v35 : v31.split("\\s")) {
                    v10.add(v35);
                }
            }
            v10.add(param1.getAbsolutePath());
        }
        v9.setVerbose(this.log.isEnabled() || this.log.isVerboseEnabled());
        v9.setStdout(this.log);
        v9.setStderr(this.log);
        int v27;
        try {
            v27 = v9.runCommand(v10.toArray(new String[v10.size()])).waitFor();
        }
        catch (Exception v23) {
            throw new DashOException("Error running signing tool", v23);
        }
        v9.waitForCompletion();
        if (v27 != 0) {
            throw new DashOException("Signing tool returned " + v27);
        }
        TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.SIGNING);
        return true;
    }

    public void copyFile(File param1) throws DashOException {
        File v3 = null;
        File v2 = null;
        TaskProgressReporter.startPhase(TaskProgressReporter.TaskPhase.WATERMARKING);
        TaskProgressReporter.reportError(Messages.WATERMARK);
        try {
            v3 = this.getOutputFile();
            v2 = FileUtils.getCanonicalFile(new File(v3, param1.getName()));
            if (this.log.isVerboseEnabled()) {
                this.log.print("Copying ");
                this.log.print(param1.getPath());
                this.log.print(" to ");
                this.log.println(v2.getPath());
            }
            FileTreeExtractor.copyFile(param1, v2, null);
            param1.delete();
            PreMarkTool v4 = new PreMarkTool(DashoCommandRuntime.getProductInfo(), this.log);
            v4.inputPath = v2.getPath();
            v4.outputPath = param1.getPath();
            v4.truncate = this.config.isKeepNativeMethodsEnabled();
            v4.setPassphrase(this.config.getCustomEncryptionFileName());
            v4.markRequested = true;
            v4.charMap = TextCodec2.forName(this.config.getStringEncryptionFileName());
            v4.watermarkString = this.config.getWatermarkText();
            v4.watermark();
        }
        catch (Exception v5) {
            throw new com.preemptive.exception.DashOException("Watermark error", v5);
        }
        finally {
            if (v2 != null) {
                v2.delete();
            }
            this.isJarFile(v3);
        }
        TaskProgressReporter.endPhase(TaskProgressReporter.TaskPhase.WATERMARKING);
    }

    public void moveFile(File param1, boolean param2) throws com.preemptive.exception.DashOException {
        this.copyRecursive(param1, param2, null);
    }

    public void copyRecursive(File param1, boolean param2, Boolean param3) throws com.preemptive.exception.DashOException {
        List<CopyType> v4 = this.config.getCopyEntries();
        if (!v4.isEmpty()) {
            if (param3 != null) {
                v4 = this.sortEntries(v4, param3);
            }
        } else {
            return;
        }
        this.extractEntries(v4, param1, param2);
    }

   public static void collectJarEntries(Set<ClassReferenceImpl> param0, File param1, LogPrintStream param2) throws IOException {
      Map<AbstractClassArchive, Set<ClassReferenceImpl>> v3 = groupByType(param0);
      if (param2.isVerboseEnabled()) {
         param2.print("Copying globally excluded classes to ");
         param2.println(param1.getPath());
      }

      boolean v4 = param2.isEnabled();

      for (AbstractClassArchive v6 : v3.keySet()) {
         Set<ClassReferenceImpl> v7 = v3.get(v6);
         ZipFile v8 = v6.getZipFile();

         for (ClassReferenceImpl v10 : v7) {
            String v11 = ClassNamePathEncoder.stripClassSuffix(v10);
            if (v4) {
               param2.print('\t');
               param2.println(v11);
            }

            File v12 = new File(param1, v11);
            if (v8 == null) {
               File v13 = new File(v6.getFile(), v11);
               FileUtilities.copyEntry(v13, v12);
            } else {
               ZipEntry var26 = findEntry(v8, v10);
               if (var26 == null) {
                  String v14 = v10.getResourceName();
                  String v15 = v14.contains("lambda_") ? v14.replaceAll("lambda_(\\d+)", "lambda-$1") : v14.replaceAll("lambda-(\\d+)", "lambda_$1");
                  var26 = v8.getEntry(v15);
                  if (var26 != null && v4) {
                     param2.println("[DashO] Found alternate lambda class: " + v15 + " for " + v14);
                  }
               }

               if (var26 == null) {
                  throw new DashOError(
                     String.format("Error copying excluded class %s from %s ", v10.getClassReference().getDottedName(), v6.getFile().getPath())
                  );
               }

               boolean var22 = false /* VF: Semaphore variable */;

               InputStream var27 = v8.getInputStream(var26);
               try {
                  var22 = true;
                  FileUtilities.writeStream(var27, v12);
                  var22 = false;
               }
               finally {
                  if (var27 != null) {
                     var27.close();
                  }
               }
            }
         }
      }
   }

    public static void collectDirEntries(Set<ModuleInfoScanner> param0, File param1, LogPrintStream param2) throws IOException {
        if (param0 == null) return;
        if (param0.size() == 0) {
            return;
        }
        if (param2.isVerboseEnabled()) {
            param2.print("Copying module-info.class to ");
            param2.println(param1.getPath());
        }
        Iterator<ModuleInfoScanner> v3 = param0.iterator();
        while (v3.hasNext()) {
            ModuleInfoScanner v4 = v3.next();
            Path v5 = v4.getModuleInfoPath();
            File v6 = v5.toFile();
            File v7 = Paths.get(param1.getPath().toString(), "module-info.class").toFile();
            FileUtilities.copyEntry(v6, v7);
        }
    }

    public static void collectEntries(Set<ClassReferenceImpl> param0, File param1, File param2, LogPrintStream param3) throws IOException {
        if (param0 == null) return;
        if (param0.isEmpty()) {
            return;
        }
        if (param3.isVerboseEnabled()) {
            param3.print("Copying globally excluded classes to ");
            param3.println(param2.getPath());
        }
        boolean v4 = param3.isEnabled();
        Iterator<ClassReferenceImpl> v5 = param0.iterator();
        boolean bl = true;
        while (true) {
            String v7 = null;
            if (!bl || (bl = false) || !true) {
                File v8 = new File(param1, v7);
                if (!v8.exists()) {
                    throw new DashOError("Error finding globally excluded class: " + v7);
                }
                File v9 = new File(param2, v7);
                FileUtilities.copyEntry(v8, v9);
            }
            if (!v5.hasNext()) return;
            ClassReferenceImpl v6 = v5.next();
            v7 = v6.getResourceName();
            if (!v4) continue;
            param3.print('\t');
            param3.println(v7);
        }
    }

    private static ZipEntry findEntry(ZipFile param0, ClassReferenceImpl param1) {
        return param0.getEntry(param1.getResourceName());
    }

    public static Map<AbstractClassArchive, Set<ClassReferenceImpl>> groupByType(Set<ClassReferenceImpl> param0) {
        HashMap<AbstractClassArchive, Set<ClassReferenceImpl>> v1 = new HashMap<AbstractClassArchive, Set<ClassReferenceImpl>>();
        if (param0 == null) {
            return v1;
        }
        return v1;
    }

    public List<CopyType> sortEntries(List<CopyType> param1, boolean param2) {
        ArrayList<CopyType> v3 = new ArrayList<CopyType>();
        for (CopyType v5 : param1) {
            boolean v6 = FileUtils.isRelativeParentPath(v5.getRelativedest());
            if (v6 ^ param2) continue;
            v3.add(v5);
        }
        return v3;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Lifted jumps to return sites
     */
    private final void extractEntries(List<CopyType> param1, File param2, boolean param3) {
        TaskProgressReporter.reportError(Messages.NON_CLASS_FILES);
        if (this.log.isVerboseEnabled()) {
            this.log.println("Copying non-class files...");
        }
        Iterator<CopyType> v4 = param1.iterator();
        while (v4.hasNext()) {
            CopyType v5 = v4.next();
            String v6 = v5.getRelativedest();
            {
                try {
                    if (v6 == null || v6.length() <= 0) {
                        this.extractEntry(v5.getSource(), param2, param3);
                        continue;
                    }
                    int v7 = v6.charAt(0) != '/' && v6.charAt(0) != '\\' ? 0 : 1;
                    this.extractEntry(v5.getSource(), new File(param2, v6.substring(v7)), param3);
                }
                catch (IOException v8x) {
                    throw new DashOError(v8x.getMessage(), v8x);
                }
            }
        }
    }

    private final void extractEntry(String param1, File param2, boolean param3) throws IOException {
        if (param1 == null) {
            throw new DashOError("Blank source for non-class file.");
        }
        if ((param1 = FileUtils.toCanonicalFileFromPath(param1).getPath()).endsWith("*.*")) {
            param1 = param1.substring(0, param1.length() - 2);
        }
        File v4 = new File(param1);
        if (param1.indexOf(42) != -1) {
            FileTreeExtractor.copyDirectory(v4, param2, NonClassFileFilter.getInstance(), this.fileVisitor);
            return;
        }
        if (v4.isDirectory()) {
            FileTreeExtractor.copyTree(v4, param2, new ResourceFileFilter(param3), this.fileVisitor);
            return;
        }
        if (FileUtils.isClassFile(v4)) {
            FileTreeExtractor.extractZip(new ZipFile(v4), param2, new ArtifactEntryFilter(param3), this.fileVisitor);
            return;
        }
        File v5 = new File(param2, v4.getName());
        if (!NonClassFileFilter.getInstance().accept(v5)) return;
        FileTreeExtractor.copyFile(v4, v5, this.fileVisitor);
    }

    public void writeJar(File param1, ZipArchiveWriter param2) throws IOException {
        this.writeJarEntry(param1, param2, false);
    }

   public void writeJarEntry(File param1, ZipArchiveWriter param2, boolean param3) throws IOException {
      JarFile v4 = new JarFile(param1, false);

      try {
         Manifest v6 = v4.getManifest();
         if (v6 == null) {
            if (!this.config.isMappingDisabled()) {
               this.log.printMessage(new UnsupportedFormatException(param1.getPath() + " does not contain a manifest"));
               this.writeManifest(param2, param3);
            }
         } else {
            if (this.log.isVerboseEnabled()) {
               this.log.print("Copying manifest from ");
               this.log.println(param1.getPath());
            }

            param2.writeManifest(new ManifestRewriter(this.classPool, this.log).rewriteManifestWithMultiRelease(v6, param3), System.currentTimeMillis());
         }
      }
      finally {
         if (v4 != null) {
            v4.close();
         }
      }
   }

    public void writeEntries(File param1, ZipArchiveWriter param2, boolean param3) throws IOException {
        if (param1.exists()) {
            if (this.log.isVerboseEnabled()) {
                this.log.print("Adding manifest ");
                this.log.println(param1.getPath());
            }
        } else {
            throw new DashOError("File " + param1.getPath() + " does not exist");
        }
        param2.writeManifest(new ManifestRewriter(this.classPool, this.log).readManifestWithMultiRelease(this.openStream(param1), param3), param1.lastModified());
    }

    public void writeManifest(ZipArchiveWriter param1, boolean param2) throws IOException {
        if (this.log.isVerboseEnabled()) {
            this.log.println("Adding default manifest");
        }
        Manifest v3 = new Manifest();
        if (param2) {
            v3.getMainAttributes().putValue("Multi-Release", "true");
        }
        param1.writeManifest(v3, System.currentTimeMillis());
    }

    public ZipArchiveWriter openJar(File param1, boolean param2, boolean param3, int param4) throws IOException {
        if (this.log.isVerboseEnabled()) {
            this.log.print("Creating Jar ");
            this.log.println(param1.getPath());
        }
        ZipArchiveWriter v5 = new ZipArchiveWriter(param1);
        v5.setCreateManifest(param2);
        v5.setCompressed(param3);
        v5.setLevel(param4);
        return v5;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final InputStream openStream(File param1) throws IOException {
        BufferedInputStream v2 = null;
        ByteArrayInputStream v6;
        try {
            v2 = new BufferedInputStream(new FileInputStream(param1), 512);
            ByteArrayOutputStream v3 = new ByteArrayOutputStream();
            FileTreeExtractor.copyStream(v2, v3);
            byte[] v4 = v3.toByteArray();
            byte v5 = v4[v4.length - 1];
            if (v5 != 10 && v5 != 13) {
                v3.write(System.getProperty("line.separator").getBytes());
            }
            v6 = new ByteArrayInputStream(v3.toByteArray());
        }
        finally {
            FileUtils.closeQuietly(v2);
        }
        return v6;
    }

}
