package com.preemptive.dasho.support.io;

import java.io.File;

public final class NonClassFileFilter
extends FileExtensionFilter {
    private static final NonClassFileFilter INSTANCE = new NonClassFileFilter();

    public static NonClassFileFilter getInstance() {
        return INSTANCE;
    }

    private NonClassFileFilter() {
    }

    @Override
    public boolean accept(File param1) {
        return VersionControlFileFilter.getInstance().accept(param1) && (param1.isDirectory() || !FileUtils.hasFileNameExtension(param1, ".class"));
    }

    @Override
    public String getDescription() {
        return "Non-Class files";
    }
}
