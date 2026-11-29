package com.preemptive.dasho.support.io;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class TextFileReader {
    private Path filePath;

    public TextFileReader(File param1) throws IOException {
        this.filePath = param1.toPath();
    }

    public String readText() throws IOException {
        byte[] v1 = Files.readAllBytes(this.filePath);
        return new String(v1, 0, v1.length, "UTF-8");
    }
}
