package com.preemptive.dasho;

import com.preemptive.dasho.FileExtensionFilter;
import com.preemptive.dasho.GradleProjectFiles;
import com.preemptive.dasho.VersionControlFileFilter;
import java.io.File;

public final class AndroidGradleProjectFilter
extends FileExtensionFilter {
    private static final AndroidGradleProjectFilter INSTANCE = new AndroidGradleProjectFilter();

    public static AndroidGradleProjectFilter getInstance() {
        return INSTANCE;
    }

    private AndroidGradleProjectFilter() {
    }

    @Override
    public boolean accept(File param1) {
        String v2 = param1.getName();
        return VersionControlFileFilter.getInstance().accept(param1) && (param1.isDirectory() || v2.equalsIgnoreCase("AndroidManifest.xml") || GradleProjectFiles.matchesAndroidPlugin(v2));
    }

    @Override
    public String getDescription() {
        return "Android Gradle Project";
    }
}

