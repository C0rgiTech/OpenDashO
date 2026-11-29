package com.preemptive.dasho;

import com.preemptive.dasho.ArchiveEntryType;
import com.preemptive.dasho.DirectoryWatcher;
import com.preemptive.dasho.FileUtils;
import java.io.File;
import java.io.FilenameFilter;

public class FileSelector
extends DirectoryWatcher {
    private File file;

    public FileSelector(File param1) {
        super(ArchiveEntryType.XML);
        this.file = param1;
        if (param1 != null && param1.getParentFile() != null) {
            this.start();
        }
    }

    @Override
    public File getSourceFile() {
        return this.file;
    }

    @Override
    public FilenameFilter getFilenameFilter() {
        return null;
    }

    @Override
    public void setFileQuietly(File param1) {
    }

    public void setFile(File param1) {
        if (param1 == null || param1.getParentFile() == null) {
            this.file = null;
            this.stop();
            return;
        }
        if (!this.isWatching() && !FileUtils.equalsFile(this.file, param1)) {
            return;
        }
        this.file = param1;
        this.start();
    }
}

