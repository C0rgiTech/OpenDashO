package com.preemptive.dasho.support.io;

import com.preemptive.dasho.android.AndroidManifestHandler;
import com.preemptive.dasho.project.xml.ClassInjectionProcessor;
import com.preemptive.dasho.bytecode.analysis.ClassMemberRegistry;
import com.preemptive.dasho.bytecode.asm.ClassReferenceCollector2;
import com.preemptive.dasho.project.xml.HibernateMappingHandler;
import com.preemptive.dasho.project.xml.MidletManifestReader;
import com.preemptive.dasho.project.xml.TaglibClassNormalizer;
import com.preemptive.dasho.project.xml.XmlDocument;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Locale;
import java.util.logging.Level;

public class OutputFileCollector
extends XmlDocument {
    public final File targetDirectory;

    public OutputFileCollector(File param1, ClassMemberRegistry param2) throws IOException {
        super(param2);
        if (param1 == null) {
            throw new IllegalArgumentException();
        }
        if (!param1.exists()) {
            throw new FileNotFoundException(param1.getPath() + " does not exist");
        }
        if (!param1.isDirectory()) {
            throw new IOException(param1.getPath() + " is not a directory");
        }
        this.targetDirectory = param1;
    }

    @Override
    public File getJarFile() {
        return this.targetDirectory;
    }

    @Override
    public String getJarPath() {
        return this.targetDirectory.getPath();
    }

    @Override
    public void readEntries() throws IOException {
        final int v1 = this.targetDirectory.getPath().length() + 1;
        this.normalize();
        this.setProgressListener(new DirectoryCopier(){

            @Override
            public void beginEntries(String param1) {
                try {
                    OutputFileCollector.this.addEntry(new File(param1));
                }
                catch (IOException v2) {
                    OutputFileCollector.reportError(v2);
                }
            }

            @Override
            public void fileCopied(File param1, File param2) throws IOException {
                if (param2.isDirectory()) {
                    return;
                }
                String v3 = param2.getName().toLowerCase();
                if (v3.endsWith(".class")) {
                    OutputFileCollector.this.setSystemId(param2.getPath().substring(v1));
                    OutputFileCollector outputFileCollector = OutputFileCollector.this;
                    OutputFileCollector.this.addClassFile(param2);
                    return;
                }
                if (v3.endsWith(".jad")) {
                    OutputFileCollector.this.addLibrary(param2);
                    return;
                }
                if (v3.endsWith(".hbm.xml")) {
                    OutputFileCollector.this.addEntry(param2);
                    return;
                }
                String v4 = param2.getPath().substring(v1).toLowerCase(Locale.ROOT).replace('\\', '/');
                if ((v4 = v4.substring(0, v4.length() - v3.length())).length() >= 1) {
                    v4 = v4.substring(0, v4.length() - 1);
                }
                if (v4.length() == 0 && v3.equals("androidmanifest.xml")) {
                    OutputFileCollector.this.addSourceFile(param2);
                    return;
                }
                if (v4.startsWith("meta-inf") && v3.endsWith(".tld")) {
                    OutputFileCollector.this.addResource(param2);
                    return;
                }
                if (v4.startsWith("meta-inf/tags") && (v3.endsWith(".tag") || v3.endsWith(".tagx"))) {
                    OutputFileCollector.this.addClassFile(param2);
                    return;
                }
                if (v4.equals("meta-inf") && v3.equals("faces-config.xml")) {
                    return;
                }
                if (v4.equals("web-inf") && v3.equals("web.xml")) {
                    OutputFileCollector.this.addDirectory(param2);
                    return;
                }
                if (v3.endsWith(".xml")) {
                    OutputFileCollector.this.addArchive(param2);
                }
            }
        });
        this.removeWhitespace();
    }

    public void setProgressListener(DirectoryCopier param1) throws IOException {
        String v2 = this.targetDirectory.getPath();
        param1.beginEntries(v2);
        try {
            param1.copyFile(this.targetDirectory);
            return;
        }
        finally {
            param1.setSourceLabel(v2);
        }
    }

    public void addResource(File param1) throws IOException {
        this.addEntry(param1);
        this.parseWithHandler(new FileInputStream(param1), new TaglibClassNormalizer(this));
    }

    public void addClassFile(File param1) {
        try {
            this.addEntry(new File(param1.getName()));
        }
        catch (IOException v2) {
            OutputFileCollector.reportError(v2);
        }
    }

    public void addDirectory(File param1) throws IOException {
        this.addEntry(param1);
        this.parseWithHandler(new FileInputStream(param1), new ClassInjectionProcessor(this));
    }

    public void addLibrary(File param1) throws IOException {
        this.addEntry(param1);
        new MidletManifestReader(this).readManifest(new FileInputStream(param1));
    }

    public void addArchive(File param1) {
        String v2 = param1.getAbsolutePath();
        try {
            this.setSystemId(v2);
            this.addDirectory(param1);
        }
        catch (IOException v3) {
            OutputFileCollector.reportError((Throwable)v3);
            logger.log(Level.WARNING, "Unable to parse XML in " + v2);
        }
    }

    public void addEntry(File param1) throws IOException {
        this.addEntry(param1);
        this.parseWithHandler(new FileInputStream(param1), new HibernateMappingHandler(this));
    }

    public void addSourceFile(File param1) throws IOException {
        this.addEntry(param1);
        this.parseWithHandler(new FileInputStream(param1), new AndroidManifestHandler(this));
    }
}
