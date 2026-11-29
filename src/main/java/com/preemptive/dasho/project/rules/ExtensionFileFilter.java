package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.io.FileUtils;
import java.io.File;
import java.io.FileFilter;

public class ExtensionFileFilter
implements FileFilter {
    public static final ExtensionFileFilter APK_FILTER = new ExtensionFileFilter(".apk", "Apk files (*.apk)");
    public static final ExtensionFileFilter JMOD_FILTER = new ExtensionFileFilter(".jmod", "Java Modules (*.jmod)");
    public static final ExtensionFileFilter MAP_FILTER = new ExtensionFileFilter(".map", "DashO map files (*.map)");
    public static final ExtensionFileFilter DOX_FILTER = new ExtensionFileFilter(".dox", "DashO Project Files (*.dox)");
    public static final ExtensionFileFilter SLKEY_FILTER = new ExtensionFileFilter(".slkey", "Shelf Life key files (*.slkey)");
    public static final ExtensionFileFilter TEXT_FILTER = new ExtensionFileFilter(".txt", "Text files (*.jmod)");
    public static final ExtensionFileFilter WAR_FILTER = new ExtensionFileFilter(".war", "War files (*.war)");
    public static final ExtensionFileFilter ZIP_FILTER = new ExtensionFileFilter(".zip", "Zip files (*.zip)");
    private final String extension;
    private final String description;

    public ExtensionFileFilter(String param1, String param2) {
        this.extension = param1;
        this.description = param2;
    }

    @Override
    public boolean accept(File param1) {
        return FileUtils.hasFileNameExtension(param1, this.extension);
    }

    public String getDescription() {
        return this.description;
    }
}
