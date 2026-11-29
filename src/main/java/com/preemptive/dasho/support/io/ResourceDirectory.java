package com.preemptive.dasho.support.io;

import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.server.ResourceLoader;
import com.preemptive.dasho.support.http.UrlResource;
import java.io.File;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.JarURLConnection;
import java.net.URL;

public class ResourceDirectory
extends UrlResource {
    private static final Logger rootPath = ResourceLoader.getLogger(ResourceDirectory.class);
    public JarURLConnection file;

    public ResourceDirectory(URL param1, boolean param2) {
        super(param1, null, param2);
    }

    @Override
    public synchronized void close() {
        this.file = null;
        super.close();
    }

    @Override
    public synchronized boolean checkConnection() {
        super.checkConnection();
        try {
            if (this.file != this.connection) {
                this.close2();
            }
        }
        catch (IOException v1) {
            rootPath.fatal(v1);
            this.file = null;
        }
        if (this.file == null) return false;
        return true;
    }

    public void close2() throws IOException {
        this.file = (JarURLConnection)this.connection;
    }

    @Override
    public boolean exists() {
        if (this.uri.endsWith("!/")) {
            return this.checkConnection();
        }
        return super.exists();
    }

    @Override
    public File getFile() throws IOException {
        return null;
    }

    @Override
    public InputStream openStream() throws IOException {
        this.checkConnection();
        if (!this.uri.endsWith("!/")) {
            return new FilterInputStream(this.getInputStreamWithCache(false)){

                @Override
                public void close() {
                    this.in = StreamRedirector.getInput();
                }
            };
        }
        URL v1 = new URL(this.uri.substring(4, this.uri.length() - 2));
        InputStream v2 = v1.openStream();
        return v2;
    }
}
