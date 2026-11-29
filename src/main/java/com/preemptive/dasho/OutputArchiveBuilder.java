package com.preemptive.dasho;

import com.preemptive.dasho.AabEntryFile;
import com.preemptive.dasho.AbstractClassArchive;
import com.preemptive.dasho.ApkEntryFile;
import com.preemptive.dasho.ArchiveReader;
import com.preemptive.dasho.ArchiveRepository;
import com.preemptive.dasho.ArtifactEntryFilter;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassNamePathEncoder;
import com.preemptive.dasho.ClassReferenceImpl;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.DashOClassPool;
import com.preemptive.dasho.DashoCommandRuntime;
import com.preemptive.dasho.FileSystemArchive;
import com.preemptive.dasho.FileTreeExtractor;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.InvalidInputException;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.ReportGenerator;
import com.preemptive.dasho.ShelfLifeConstants;
import com.preemptive.dasho.TransformationStep;
import com.preemptive.dasho.ZipArchiveWriter;
import com.preemptive.dasho.UnsupportedFormatException;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.zip.ZipEntry;

public abstract class OutputArchiveBuilder
extends TransformationStep {
    public Map<AbstractClassArchive, List<ClassInfo>> entriesByClass = new HashMap<AbstractClassArchive, List<ClassInfo>>();
    public Map<AbstractClassArchive, Set<ClassReferenceImpl>> writtenEntries;
    public final ArchiveRepository archiveOptions;
    private final DashOClassPool classPool;
    private Map<ClassInfo, String> entryNames;
    public File outputFile = null;
    public final Set<File> processedClasses;

    public OutputArchiveBuilder(LogPrintStream param1, ClassRepository param2, ProjectConfig param3, ReportGenerator param4, DashOClassPool param5) {
        super(param1, param2, param3, param4);
        this.archiveOptions = param5.getInputOptions();
        this.classPool = param5;
        this.processedClasses = new HashSet<File>();
    }

    @Override
    public void execute() throws IOException, DashOException {
        block5: {
            Iterator<File> v1;
            this.outputFile = null;
            try {
                this.entriesByClass.clear();
                this.processedClasses.clear();
                this.outputFile = this.getOutputFile();
                this.entryNames = DashoCommandRuntime.analyzeReportFile(this.outputFile, this.sourceRoot);
                OutputArchiveBuilder outputArchiveBuilder = this;
                outputArchiveBuilder.deleteFile(outputArchiveBuilder.outputFile);
                this.clear();
                this.close();
                OutputArchiveBuilder outputArchiveBuilder2 = this;
                outputArchiveBuilder2.isJarFile(outputArchiveBuilder2.outputFile);
                this.prepareDestination();
                if (this.config.isMavenProject()) {
                    for (File v2 : this.processedClasses) {
                        this.isDirectory(v2);
                    }
                }
                if (!this.config.isKeepPublicApiEnabled()) break block5;
                v1 = this.processedClasses.iterator();
            }
            catch (Throwable v3) {
                if (this.outputFile == null) throw v3;
                OutputArchiveBuilder outputArchiveBuilder = this;
                outputArchiveBuilder.isJarFile(outputArchiveBuilder.outputFile);
                this.outputFile = null;
                throw v3;
            }
            while (v1.hasNext()) {
                File v2;
                v2 = v1.next();
                this.copyFile(v2);
            }
        }
        if (this.outputFile == null) return;
        this.isJarFile(this.outputFile);
        this.outputFile = null;
    }

    private final void clear() {
        AbstractClassArchive v2;
        HashSet<AbstractClassArchive> v1 = new HashSet<AbstractClassArchive>();
        this.writtenEntries = TransformationStep.groupByType(this.classPool.getKeptClasses());
        this.writtenEntries.keySet().forEach(param1 -> {
            if (!this.entriesByClass.containsKey(param1)) {
                this.entriesByClass.put((AbstractClassArchive)param1, new ArrayList());
            }
        });
        if (this.classPool.isAndroidMode() && (v2 = this.archiveOptions.addArchive(this.config.getSecondaryReportFile(), this.config)) != null) {
            v1.add(v2);
        }
        if (this.config.isNameMappingLoaded() && (v2 = this.archiveOptions.addArchive(this.config.getStatisticsFile(), this.config)) != null) {
            v1.add(v2);
        }
        if ((v2 = this.archiveOptions.addArchive(this.config.getCacheFile(), this.config)) != null) {
            v1.add(v2);
        }
        AbstractClassArchive v3 = this.createEntry(v1);
        Iterator<ClassInfo> v4 = this.classPool.getAllClassNames().iterator();
        while (v4.hasNext()) {
            ClassInfo v5 = v4.next();
            String v6 = v5.getOriginalName();
            AbstractClassArchive v7 = this.classPool.getArchiveEntry(v5);
            if (v7 == null) {
                v7 = this.archiveOptions.getArchiveForClassName(v6);
            }
            if (v7 == null) {
                v7 = this.archiveOptions.getSingleArchive();
            }
            if (v7 == null && v6.contains("$")) {
                int v8 = v6.lastIndexOf(36);
                while (v7 == null && v8 > -1) {
                    v6 = v6.substring(0, v8);
                    v7 = this.archiveOptions.getArchiveForClassName(v6);
                    v8 = v6.lastIndexOf(36);
                }
            }
            if (v7 == null) {
                throw new DashOError(v5.getSimpleName() + " not correctly based within an inputpath entry.");
            }
            if (v3 != null && v1.contains(v7)) {
                v7 = v3;
            }
            List v8 = this.entriesByClass.computeIfAbsent(v7, param0 -> new ArrayList());
            v8.add(v5);
        }
        return;
    }

   private final AbstractClassArchive createEntry(Set<AbstractClassArchive> param1) {
      if (param1.isEmpty()) {
         return null;
      } else {
         AbstractClassArchive v2 = null;
         AbstractClassArchive v3 = null;

         for (AbstractClassArchive v5 : this.archiveOptions) {
            if (!ShelfLifeConstants.SHELF_LIFE_JARS.contains(v5.getRootFile().getName())) {
               if (v5 instanceof ArchiveReader || v5 instanceof ApkEntryFile) {
                  v2 = v5;
                  break;
               }

               if (v3 == null) {
                  v3 = v5;
               }
            }
         }

         if (v2 == null) {
            v2 = v3;
         }

         StringBuilder var7 = new StringBuilder();

         for (AbstractClassArchive v6 : param1) {
            if (var7.length() > 0) {
               var7.append(", ");
            }

            var7.append(v6.getFile().toString());
         }

         String var9 = var7.toString();
         if (v2 == null) {
            this.log
               .printMessage(
                  new UnsupportedFormatException("Unable to merge runtime libraries. Please make sure these files are included with your application: " + var9)
               );
         } else {
            this.log.printMessage(new InvalidInputException("Runtime libraries: " + var9 + " merged with contents of: " + v2.getFile()));
         }

         return v2;
      }
   }

    private final void close() throws IOException, DashOException {
        TreeSet v1 = new TreeSet(this.entriesByClass.keySet());
        HashSet v2 = new HashSet();
        if (this.config.isIncrementalEnabled()) {
            List v3 = FileUtils.normalizeFileList(this.config.getPathEntries());
            v2 = new HashSet();
            for (Object v8 : v3) {
                File v5 = (File)v8;
                v2.add(v5.getCanonicalFile());
            }
        }
        for (Object v9 : v1) {
            AbstractClassArchive v4 = (AbstractClassArchive)v9;
            List v5 = (List)this.entriesByClass.get(v4);
            Collections.sort(v5);
            if (v4 instanceof ArchiveReader) {
                ArchiveReader v6 = (ArchiveReader)v4;
                v2.remove(v6.getFile());
                this.addJarClasses(v6, v5, (Set)this.writtenEntries.get(v6));
                continue;
            }
            if (v4 instanceof ApkEntryFile) {
                ApkEntryFile v6 = (ApkEntryFile)v4;
                v2.remove(v6.getFile());
                this.addDexClasses(v6, v5, (Set)this.writtenEntries.get(v6));
                continue;
            }
            if (v4 instanceof AabEntryFile) {
                AabEntryFile v6 = (AabEntryFile)v4;
                v2.remove(v6.getFile());
                this.addAndroidClasses(v6, v5, (Set)this.writtenEntries.get(v6));
                continue;
            }
            FileSystemArchive v6 = (FileSystemArchive)v4;
            this.addLibraryClasses(v6, v5, (Set)this.writtenEntries.get(v6));
        }
        if (this.config.isIncrementalEnabled() && !v2.isEmpty()) {
            for (Object v10 : v2) {
                File v11 = (File)v10;
                ArchiveReader v12 = new ArchiveReader(this.log, this.config, v11);
                this.addJarClasses(v12, Collections.emptyList(), Collections.emptySet());
            }
        }
    }

    public abstract void addJarClasses(ArchiveReader var1, List<ClassInfo> var2, Set<ClassReferenceImpl> var3) throws IOException, DashOException;

    public abstract void addDexClasses(ApkEntryFile var1, List<ClassInfo> var2, Set<ClassReferenceImpl> var3) throws IOException, DashOException;

    public abstract void addAndroidClasses(AabEntryFile var1, List<ClassInfo> var2, Set<ClassReferenceImpl> var3) throws IOException, DashOException;

    public abstract void addLibraryClasses(FileSystemArchive var1, List<ClassInfo> var2, Set<ClassReferenceImpl> var3) throws IOException, DashOException;

    public abstract void prepareDestination() throws DashOException;

    public boolean isOpen() {
        return this.classPool.isInitialized();
    }

    public void buildArchive(File param1, List<ClassInfo> param2, Set<ClassReferenceImpl> param3) throws IOException {
        if (this.log.isVerboseEnabled()) {
            this.log.print("Copying classes to ");
            this.log.println(param1.getPath());
        }
        boolean v4 = this.log.isEnabled();
        Iterator<ClassInfo> v5 = param2.iterator();
        while (true) {
            if (!v5.hasNext()) {
                TransformationStep.collectEntries(param3, this.outputFile, param1, this.log);
                File v13 = new File(this.outputFile, "module-info.class");
                if (!v13.exists()) return;
                FileTreeExtractor.copyFile(FileUtils.getCanonicalFile(v13), new File(param1, "module-info.class"), null);
                return;
            }
            ClassInfo v6 = v5.next();
            String v7 = this.getEntryName(v6);
            if (v4) {
                this.log.print('\t');
                this.log.println(v7);
            }
            FileTreeExtractor.copyFile(FileUtils.getCanonicalFile(new File(this.outputFile, v7)), new File(param1, v7), null);
        }
    }

    public void writeArchive(AbstractClassArchive param1, File param2, File param3, List<ClassInfo> param4, Set<ClassReferenceImpl> param5) throws IOException, DashOException {
        ZipArchiveWriter v6 = null;
        try {
            v6 = this.openJar(param2, this.config.isChecksEnabled(), this.config.isMakeSyntheticEnabled(), this.config.getOptimizationLevel());
            if (param3 != null) {
                this.writeJar(param3, v6);
            }
            v6.addArchive(param1.getZipFile(), new ArtifactEntryFilter(false), this.fileVisitor);
            boolean v7 = this.log.isEnabled();
            for (ClassInfo v8 : param4) {
                String v10 = this.getEntryName(v8);
                if (v7) {
                    this.log.print('\t');
                    this.log.println(v10);
                }
                File v11 = FileUtils.getCanonicalFile(new File(this.outputFile, v10));
                ZipEntry v12 = new ZipEntry(v10.replace(File.separatorChar, '/'));
                v12.setTime(v11.lastModified());
                v6.writeFileEntry((ZipEntry)v12, v11);
            }
            if (param5 != null) {
                Iterator<ClassReferenceImpl> v13 = param5.iterator();
                while (v13.hasNext()) {
                    String v10 = ClassNamePathEncoder.stripClassSuffix(v13.next());
                    if (v7) {
                        this.log.print('\t');
                        this.log.println(v10);
                    }
                    File v11 = FileUtils.getCanonicalFile(new File(this.outputFile, v10));
                    ZipEntry v12 = new ZipEntry(v10);
                    v12.setTime(v11.lastModified());
                    v6.writeFileEntry((ZipEntry)v12, v11);
                }
            }
        } finally {
            if (v6 != null) {
                v6.finish();
            }
        }
    }

    private final String getEntryName(ClassInfo param1) {
        String v2;
        String string = v2 = this.entryNames == null ? null : this.entryNames.get(param1);
        if (v2 == null) {
            throw new DashOError("No output path was recorded for " + param1.getSimpleName());
        }
        return v2;
    }
}

