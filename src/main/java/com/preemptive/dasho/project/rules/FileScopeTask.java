package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.io.ArchiveEntryType;
import com.preemptive.dasho.support.io.DirectoryWatcher;
import com.preemptive.dasho.support.io.FileUtils;
import com.preemptive.dasho.support.logging.InvalidInputException;
import com.preemptive.dasho.support.logging.LogPrintStream;
import com.preemptive.dasho.support.io.PathMapCache;
import com.preemptive.dasho.project.model.Project;
import java.io.File;
import java.io.FilenameFilter;

public class FileScopeTask
extends DirectoryWatcher {
    private File sourceFile;
    private final LogPrintStream logStream;

    public FileScopeTask(Project param1, LogPrintStream param2) {
        super(ArchiveEntryType.YAML);
        this.logStream = param2;
        this.sourceFile = PathMapCache.getCacheDirectory(param1);
        if (this.sourceFile != null) {
            this.start();
        }
    }

    @Override
    public File getSourceFile() {
        return this.sourceFile;
    }

    @Override
    public FilenameFilter getFilenameFilter() {
        return new FilenameFilter(){

            @Override
            public boolean accept(File param1, String param2) {
                return param2.endsWith(".pathmap");
            }
        };
    }

    @Override
    public void setFileQuietly(File param1) {
        this.logStream.printMessage(new InvalidInputException(String.format("The inputs have changed on disk. Please refresh the project. (Build variant: %s)", FileUtils.stripExtensionPath(param1.getName()))));
    }

    public void execute(Project param1) {
        if (!param1.isMode()) {
            this.stop();
            return;
        }
        File v2 = PathMapCache.getCacheDirectory(param1);
        if (v2 == null) {
            return;
        }
        if (!v2.exists()) {
            v2.mkdirs();
        }
        if (!this.isWatching() && !FileUtils.equalsFile(v2, this.sourceFile)) {
            return;
        }
        this.sourceFile = v2;
        this.start();
    }
}
