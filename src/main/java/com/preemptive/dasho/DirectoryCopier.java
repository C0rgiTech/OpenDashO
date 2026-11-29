package com.preemptive.dasho;

import com.preemptive.dasho.ClassFileParser;
import com.preemptive.dasho.VersionControlFileFilter;
import java.io.File;
import java.io.IOException;

public abstract class DirectoryCopier
extends ClassFileParser {
    public void copyFile(File param1) throws IOException {
        this.copyDirectory(param1, param1);
    }

    private final void copyDirectory(File param1, File param2) throws IOException {
        File[] v3 = null;
        for (File v6 : param2.listFiles((java.io.FileFilter)VersionControlFileFilter.getInstance())) {
            if (v6.isDirectory()) continue;
            this.fileCopied(param1, v6);
        }
        for (File v6 : v3) {
            if (!v6.isDirectory()) continue;
            this.fileCopied(param1, v6);
            this.copyDirectory(param1, v6);
        }
    }

    public abstract void fileCopied(File var1, File var2) throws IOException;
}

