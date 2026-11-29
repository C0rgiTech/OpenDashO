package com.preemptive.dasho.support.io;
import com.preemptive.dasho.support.io.AbstractClassArchive;


import com.preemptive.dasho.android.AabEntryFile;
import com.preemptive.dasho.android.ApkEntryFile;
import com.preemptive.dasho.support.io.ArchiveReader;
import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.bytecode.model.ClassReferenceImpl;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.dasho.engine.DashOClassPool;
import com.preemptive.dasho.support.io.FileSystemArchive;
import com.preemptive.dasho.support.io.FileUtilities;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.logging.InvalidInputException;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.logging.Messages;
import com.preemptive.dasho.support.io.OutputArchiveBuilder;
import com.preemptive.dasho.project.model.ProjectConfig;
import com.preemptive.dasho.support.logging.ReportGenerator;
import com.preemptive.dasho.engine.TaskProgressReporter;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.Iterator;

public final class DestinationWriter
extends OutputArchiveBuilder {
    private final File destination;
    private final Set<String> metadataDirectories;
    private File apkClassesFile;
    public ArrayList<String> inputJarNames = new ArrayList();

    public DestinationWriter(LogPrintStream param1, ClassRepository param2, ProjectConfig param3, ReportGenerator param4, DashOClassPool param5) {
        this(param1, param2, param3, param4, param3.getLibraryDirectory(), param5);
    }

    public DestinationWriter(LogPrintStream param1, ClassRepository param2, ProjectConfig param3, ReportGenerator param4, File param5, DashOClassPool param6) {
        super(param1, param2, param3, param4, param6);
        if (param5 == null) {
            param5 = this.resolveFile("dashoed");
            param1.printMessage(new InvalidInputException("No destination specified, using " + param5.getPath()));
        }
        this.destination = param5;
        this.metadataDirectories = this.computeMetadataDirectories();
    }

    @Override
    public void prepareDestination() throws DashOException {
        this.moveFile(this.destination, true);
    }

    @Override
    public final void execute() throws IOException, DashOException {
        TaskProgressReporter.reportError(Messages.OUTPUT_DIRECTORY);
        super.execute();
    }

    @Override
    public void addJarClasses(ArchiveReader param1, List<ClassInfo> param2, Set<ClassReferenceImpl> param3) throws IOException, DashOException {
        File v4 = param1.getFile();
        File v5 = new File(this.destination, FileUtils.getRelativePathForAny(v4, this.metadataDirectories));
        this.processedClasses.add(v5);
        this.writeArchive(param1, v5, v4, param2, param3);
        this.inputJarNames.add(v4.getName());
        if (v4 == null || this.inputJarNames.size() <= 1) {
            return;
        }
        for (int v6 = 0; v6 < this.inputJarNames.size(); v6++) {
            for (int v7 = v6 + 1; v7 < this.inputJarNames.size(); v7++) {
                if (!this.inputJarNames.get(v7).equals(this.inputJarNames.get(v6))) continue;
                this.isJarFile(this.destination);
                throw new DashOError(String.format("Multiple input jars have the same name, %s, and the Merge Inputs option is not enabled", new Object[]{this.inputJarNames.get(v6)}));
            }
        }
    }

    @Override
    public void addDexClasses(ApkEntryFile param1, List<ClassInfo> param2, Set<ClassReferenceImpl> param3) throws IOException, DashOException {
        File v4 = File.createTempFile("dasho_apk_classes", ".jar");
        FileUtils.deleteRecursively(v4);
        this.writeArchive(param1, v4, null, param2, param3);
        this.apkClassesFile = param1.resolveOutput(this.destination, v4);
        if (this.isOpen()) {
            this.injectNativeRuntime(this.destination);
        }
    }

    @Override
    public void addAndroidClasses(AabEntryFile param1, List<ClassInfo> param2, Set<ClassReferenceImpl> param3) throws IOException, DashOException {
        File v4 = File.createTempFile("dasho_aab_classes", ".jar");
        FileUtils.deleteRecursively(v4);
        this.writeArchive(param1, v4, null, param2, param3);
        param1.extractBundle(this.destination, v4);
    }

    @Override
    public void addLibraryClasses(FileSystemArchive param1, List<ClassInfo> param2, Set<ClassReferenceImpl> param3) throws IOException, DashOException {
        File v4 = new File(this.destination, FileUtils.getRelativePathForAny(param1.getFile(), this.metadataDirectories));
        this.buildArchive(v4, param2, param3);
    }

   private final Set<String> computeMetadataDirectories() {
      TreeSet<File> v1 = new TreeSet<File>();

      for (AbstractClassArchive v3 : this.archiveOptions) {
         File v4 = v3.getFile().getParentFile();
         if (v4 != null) {
            var v5 = v4;

            while (v5 != null) {
               var v6 = v5.getName().toLowerCase();
               v5 = v5.getParentFile();
               if (v6.equals("web-inf") || v6.equals("meta-inf")) {
                  v4 = v5;
                  break;
               }
            }

            if (v4 != null) {
               v1.add(v4);
            }
         }
      }

      TreeSet<String> var7 = new TreeSet<String>();

      while (!v1.isEmpty()) {
         File var8 = v1.first();
         var7.add(var8.getPath() + File.separatorChar);
         Iterator<File> var9 = v1.iterator();

         while (var9.hasNext()) {
            File var10 = var9.next();
            if (var10 == var8 || FileUtils.isParentPrefix(var8, var10)) {
               var9.remove();
            }
         }
      }

      return var7;
   }

    public File getApkClassesFile() {
        return this.apkClassesFile;
    }

    private final void injectNativeRuntime(File param1) throws DashOException {
        Set<String> v2 = this.findSupportedAbis(param1);
        if (v2.isEmpty()) {
            throw new DashOError("HookCheck requires a native library directory (lib/arm64-v8a/ or lib/armeabi-v7a/) in the target APK - no supported ABI found.");
        }
        for (String v4 : v2) {
            String v5 = "/native/" + v4 + "/libcorekit.so";
            File v6 = new File(new File(param1, "lib"), v4);
            if (!v6.exists() && !v6.mkdirs()) {
                throw new DashOError("Unable to create target native library directory: " + v6.getAbsolutePath());
            }
            File v7 = new File(v6, "libcorekit.so");
            try {
                InputStream v8 = this.getClass().getResourceAsStream(v5);
                try {
                    if (v8 == null) {
                        throw new DashOError("Missing native runtime in DashO resources: " + v5 + ". Run patchPrebuiltNativeCrc / patchNativeCrcBaseline before building.");
                    }
                    FileUtilities.writeStream(v8, v7);
                }
                finally {
                    if (v8 != null) {
                        v8.close();
                    }
                }
            }
            catch (IOException v8) {
                throw new DashOError("Failed to inject native runtime " + v5 + " into " + v7.getAbsolutePath(), v8);
            }
        }
    }

    private final Set<String> findSupportedAbis(File param1) {
        LinkedHashSet<String> v2 = new LinkedHashSet<String>();
        File v3 = new File(param1, "lib");
        if (!v3.isDirectory()) {
            return v2;
        }
        for (String v5 : Arrays.asList("arm64-v8a", "armeabi-v7a")) {
            File v6 = new File(v3, v5);
            if (!v6.isDirectory()) continue;
            v2.add(v5);
        }
        return v2;
    }
}
