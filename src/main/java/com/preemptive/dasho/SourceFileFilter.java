package com.preemptive.dasho;

import com.preemptive.dasho.ExtensionFileFilter;
import com.preemptive.dasho.FileExtensionFilter;
import com.preemptive.dasho.JarFileFilter;
import java.io.File;

public class SourceFileFilter
extends FileExtensionFilter {
    public static final SourceFileFilter JAR_OR_ZIP = new SourceFileFilter(JarFileFilter.getInstance(), ExtensionFileFilter.ZIP_FILTER, "Jar or Zip files (*.jar, *.zip)");
    public static final SourceFileFilter JAR_OR_MODULE = new SourceFileFilter(JarFileFilter.getInstance(), ExtensionFileFilter.JMOD_FILTER, "Jar or Module files (*.jar, *.jmod)");
    public static final SourceFileFilter WAR_JAR_OR_ZIP = new SourceFileFilter(JAR_OR_ZIP, ExtensionFileFilter.WAR_FILTER, "War, Jar, or Zip files (*.war, *.jar, *.zip)");
    public static final SourceFileFilter DIRECTORY_JAR_APK_ZIP = new SourceFileFilter(JAR_OR_ZIP, ExtensionFileFilter.APK_FILTER, "Directories, Jar, Apk, or Zip files (*.jar, *.apk, *.zip)");
    public static final SourceFileFilter DIRECTORY_JAR_MODULE_APK_ZIP = new SourceFileFilter(DIRECTORY_JAR_APK_ZIP, ExtensionFileFilter.JMOD_FILTER, "Directories, Jar, Module, APK, or Zip files (*.jar, *.jmod, *.apk, *.zip)");
    public static final SourceFileFilter DIRECTORY_JAR_WAR_APK_ZIP = new SourceFileFilter(DIRECTORY_JAR_APK_ZIP, ExtensionFileFilter.WAR_FILTER, "Directories, Jar, War, Apk, or Zip files (*.jar, *.war, *.apk, *.zip)");
    private final FileExtensionFilter baseFilter;
    private final ExtensionFileFilter extension;
    private final String description;

    public SourceFileFilter(FileExtensionFilter param1, ExtensionFileFilter param2, String param3) {
        this.baseFilter = param1;
        this.extension = param2;
        this.description = param3;
    }

    @Override
    public boolean accept(File param1) {
        if (this.baseFilter.accept(param1)) return true;
        if (!this.extension.accept(param1)) return false;
        return true;
    }

    @Override
    public String getDescription() {
        return this.description;
    }
}

