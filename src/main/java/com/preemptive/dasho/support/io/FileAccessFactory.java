package com.preemptive.dasho.support.io;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;

public class FileAccessFactory {
    public File getFile(String param1) {
        return new File(param1);
    }

    public File resolveChildFile(File param1, String param2) {
        return new File(param1, param2);
    }

    public InputStream openInputStream(File param1) throws FileNotFoundException {
        return new FileInputStream(param1);
    }
}
