package com.preemptive.dasho;

import com.preemptive.dasho.FileExtensionFilter;
import java.io.File;

public final class AnyFileFilter
extends FileExtensionFilter {
    private static final AnyFileFilter INSTANCE = new AnyFileFilter();

    public static AnyFileFilter getInstance() {
        return INSTANCE;
    }

    private AnyFileFilter() {
    }

    @Override
    public boolean accept(File param1) {
        return true;
    }

    @Override
    public String getDescription() {
        return "Any File";
    }
}

