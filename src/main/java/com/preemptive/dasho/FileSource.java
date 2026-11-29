package com.preemptive.dasho;

import com.preemptive.dasho.ClassFileSource;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public final class FileSource
extends ClassFileSource {
    private final File file;

    public FileSource(String param1, File param2) {
        super(param1);
        this.file = param2;
    }

    public String toString() {
        String string;
        try {
            string = this.file.getCanonicalPath().toString();
        }
        catch (IOException iOException) {
            return this.file.toString();
        }
        return string;
    }

    @Override
    public InputStream openStream() throws IOException {
        return new BufferedInputStream(new FileInputStream(this.file), 512);
    }
}

