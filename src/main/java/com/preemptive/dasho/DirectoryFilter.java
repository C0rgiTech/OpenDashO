package com.preemptive.dasho;

import com.preemptive.dasho.FileExtensionFilter;
import com.preemptive.dasho.VersionControlFileFilter;
import java.io.File;

public final class DirectoryFilter
extends FileExtensionFilter {
    private static final DirectoryFilter INSTANCE = new DirectoryFilter();

    public static DirectoryFilter getInstance() {
        return INSTANCE;
    }

    private DirectoryFilter() {
    }

    @Override
    public boolean accept(File param1) {
        return param1.isDirectory() && VersionControlFileFilter.getInstance().accept(param1);
    }

    @Override
    public String getDescription() {
        return "Directories";
    }
}

