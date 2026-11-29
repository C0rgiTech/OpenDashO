package com.preemptive.dasho;

import com.preemptive.dasho.ClassFileSource;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class ZipArchiveEntry
extends ClassFileSource {
    private final ZipFile zipFile;
    private final ZipEntry zipEntry;

    public ZipArchiveEntry(String param1, ZipFile param2, ZipEntry param3) {
        super(param1);
        this.zipFile = param2;
        this.zipEntry = param3;
    }

    public String toString() {
        String string;
        try {
            string = new URL("jar:" + new File(this.zipFile.getName()).toURI().toURL().toString() + "!/" + this.zipEntry.getName()).toString();
        }
        catch (MalformedURLException v1) {
            throw new RuntimeException(v1);
        }
        return string;
    }

    @Override
    public InputStream openStream() throws IOException {
        return new BufferedInputStream(this.zipFile.getInputStream(this.zipEntry), 512);
    }
}

