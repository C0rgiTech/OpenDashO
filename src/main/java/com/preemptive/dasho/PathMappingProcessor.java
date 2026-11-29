package com.preemptive.dasho;

import com.preemptive.dasho.AabEntryFile;
import com.preemptive.dasho.ApkEntryFile;
import com.preemptive.dasho.ArchiveReader;
import com.preemptive.dasho.ClassInfo;
import com.preemptive.dasho.ClassReferenceImpl;
import com.preemptive.dasho.ClassRepository;
import com.preemptive.dasho.DashOClassPool;
import com.preemptive.dasho.FileSystemArchive;
import com.preemptive.dasho.LogPrintStream;
import com.preemptive.dasho.OutputArchiveBuilder;
import com.preemptive.dasho.PathMapConfig;
import com.preemptive.dasho.ProjectConfig;
import com.preemptive.dasho.ReportGenerator;
import com.preemptive.exception.DashOError;
import com.preemptive.exception.DashOException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Set;

public class PathMappingProcessor
extends OutputArchiveBuilder {
    private final PathMapConfig pathMappings;

    public PathMappingProcessor(LogPrintStream param1, ClassRepository param2, ProjectConfig param3, ReportGenerator param4, PathMapConfig param5, DashOClassPool param6) {
        super(param1, param2, param3, param4, param6);
        this.pathMappings = param5;
    }

    @Override
    public void addJarClasses(ArchiveReader param1, List<ClassInfo> param2, Set<ClassReferenceImpl> param3) throws IOException, DashOException {
        File v4 = param1.getRootFile().getAbsoluteFile();
        File v5 = this.pathMappings.normalizePath(v4);
        if (v5 == null) {
            if (this.isApkFile(v4)) {
                return;
            }
            throw new DashOException("Could not find the output for: " + v4.getPath());
        }
        this.processedClasses.add(v5);
        this.writeArchive(param1, v5, v4, param2, param3);
    }

    @Override
    public void addAndroidClasses(AabEntryFile param1, List<ClassInfo> param2, Set<ClassReferenceImpl> param3) throws IOException, DashOException {
        throw new DashOError("Unexpected APK file in path map.");
    }

    @Override
    public void addDexClasses(ApkEntryFile param1, List<ClassInfo> param2, Set<ClassReferenceImpl> param3) throws IOException, DashOException {
        throw new DashOError("Unexpected APK file in path map.");
    }

    @Override
    public void addLibraryClasses(FileSystemArchive param1, List<ClassInfo> param2, Set<ClassReferenceImpl> param3) throws IOException, DashOException {
        File v4 = param1.getRootFile().getAbsoluteFile();
        File v5 = this.pathMappings.normalizePath(v4);
        if (!v5.exists() && !v5.mkdirs()) {
            throw new RuntimeException("Could not create output directory " + v5.getAbsolutePath());
        }
        this.buildArchive(v5, param2, param3);
    }

    @Override
    public void prepareDestination() throws DashOException {
    }

    private final boolean isApkFile(File param1) throws IOException {
        if (PathMappingProcessor.copyOutput(param1, this.config.getSecondaryReportFile())) return true;
        if (PathMappingProcessor.copyOutput(param1, this.config.getCacheFile())) return true;
        if (!PathMappingProcessor.copyOutput(param1, this.config.getStatisticsFile())) return false;
        return true;
    }

    private static boolean copyOutput(File param0, File param1) throws IOException {
        File v2 = param1.getAbsoluteFile();
        if (!v2.exists()) {
            return param0.equals(v2);
        }
        return Files.isSameFile(param0.toPath(), v2.toPath());
    }
}

