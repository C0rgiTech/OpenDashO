package com.preemptive.dasho;

import com.preemptive.dasho.FileExtensionFilter;
import java.io.File;

public class AndroidPackageFileFilter
extends FileExtensionFilter {
    @Override
    public boolean accept(File param1) {
        if (param1.isDirectory()) {
            return true;
        }
        String v2 = param1.getName().toLowerCase();
        if (v2.endsWith(".apk")) return true;
        if (!v2.endsWith(".aab")) return false;
        return true;
    }

    @Override
    public String getDescription() {
        return "Android packages (*.apk, *.aab)";
    }
}

