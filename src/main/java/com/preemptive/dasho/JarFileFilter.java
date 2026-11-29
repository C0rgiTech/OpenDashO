package com.preemptive.dasho;

import com.preemptive.dasho.FileExtensionFilter;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.VersionControlFileFilter;
import java.io.File;

public final class JarFileFilter
extends FileExtensionFilter {
    private static final JarFileFilter INSTANCE = new JarFileFilter();

    public static JarFileFilter getInstance() {
        return INSTANCE;
    }

    private JarFileFilter() {
    }

    @Override
    public boolean accept(File param1) {
        if (!VersionControlFileFilter.getInstance().accept(param1)) return false;
        if (param1.isDirectory()) return true;
        if (!FileUtils.isClassFile(param1)) return false;
        return true;
    }

    @Override
    public String getDescription() {
        return "Jar files (*.jar)";
    }
}

