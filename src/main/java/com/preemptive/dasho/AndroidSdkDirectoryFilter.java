package com.preemptive.dasho;

import com.preemptive.dasho.FileExtensionFilter;
import com.preemptive.dasho.VersionControlFileFilter;
import java.io.File;

public class AndroidSdkDirectoryFilter
extends FileExtensionFilter {
    private static final AndroidSdkDirectoryFilter INSTANCE = new AndroidSdkDirectoryFilter();

    public static AndroidSdkDirectoryFilter getInstance() {
        return INSTANCE;
    }

    private AndroidSdkDirectoryFilter() {
    }

    @Override
    public boolean accept(File param1) {
        if (!param1.isDirectory()) return false;
        if (!VersionControlFileFilter.getInstance().accept(param1)) return false;
        return true;
    }

    @Override
    public String getDescription() {
        return "Android SDK Home";
    }
}

