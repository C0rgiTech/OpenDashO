package com.preemptive.dasho.support.io;

import java.io.File;
import java.io.FileFilter;
import java.io.FilenameFilter;

public abstract class FileExtensionFilter
extends javax.swing.filechooser.FileFilter
implements FileFilter,
FilenameFilter {
    @Override
    public boolean accept(File param1, String param2) {
        return this.accept(new File(param1, param2));
    }
}
