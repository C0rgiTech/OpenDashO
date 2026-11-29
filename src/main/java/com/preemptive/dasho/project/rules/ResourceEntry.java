package com.preemptive.dasho.project.rules;

import com.preemptive.dasho.support.http.UrlResource;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

public class ResourceEntry
extends UrlResource {
    private String errorMessage = null;

    public ResourceEntry(URL param1, String param2) {
        super(param1, null);
        this.errorMessage = param2;
    }

    @Override
    public boolean exists() {
        return false;
    }

    @Override
    public long getSize() {
        return -1L;
    }

    @Override
    public boolean isDirectory() {
        return false;
    }

    @Override
    public long getLastModified() {
        return -1L;
    }

    @Override
    public File getFile() {
        return null;
    }

    @Override
    public InputStream openStream() throws IOException {
        throw new FileNotFoundException(this.errorMessage);
    }

    @Override
    public String[] getPathSegments() {
        return null;
    }

    @Override
    public String toString() {
        return super.toString() + "; BadResource=" + this.errorMessage;
    }
}
