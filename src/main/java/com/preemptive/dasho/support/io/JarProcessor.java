package com.preemptive.dasho.support.io;

import com.preemptive.dasho.bytecode.asm.ClassFileParser;
import com.preemptive.dasho.support.logging.DashoLogger;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarInputStream;
import java.util.jar.Manifest;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class JarProcessor
extends ClassFileParser {
    private JarInputStream jarStream;
    private JarFile jarFile;
    private Logger LOGGER = DashoLogger.getInstance();

    public abstract void processEntry(JarEntry var1) throws IOException;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void processStream(JarInputStream param1) throws IOException {
        this.jarStream = param1;
        try {
            JarEntry v2;
            while ((v2 = this.jarStream.getNextJarEntry()) != null) {
                try {
                    this.processEntry(v2);
                }
                catch (Exception v3) {
                    String v4 = JarProcessor.sanitizeName(v2.getName());
                    this.LOGGER.log(Level.WARNING, "Issue processing: " + v4, v3);
                }
            }
            return;
        }
        finally {
            FileUtils.closeQuietly(this.jarStream);
            this.jarStream = null;
        }
    }

    public void processJarFile(JarFile param1) throws IOException {
        this.jarFile = param1;
        try {
            Enumeration<JarEntry> v2 = param1.entries();
            while (v2.hasMoreElements()) {
                this.processEntry(v2.nextElement());
            }
            return;
        }
        finally {
            this.jarFile.close();
            this.jarFile = null;
        }
    }

    public Manifest getManifest() {
        return this.jarStream == null ? null : this.jarStream.getManifest();
    }

    public InputStream openEntry(JarEntry param1) throws IOException {
        if (this.jarFile != null) {
            return this.jarFile.getInputStream(param1);
        }
        return new BufferedInputStream(this.jarStream){

            @Override
            public void close() throws IOException {
                JarProcessor.this.jarStream.closeEntry();
            }
        };
    }

    private static String sanitizeName(String param0) {
        if (param0 == null) {
            return "";
        }
        return param0.replaceAll("[\r\n\t]", "_");
    }
}
