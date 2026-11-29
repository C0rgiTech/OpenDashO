package com.preemptive.dasho;

import com.preemptive.dasho.ClassMemberRegistry;
import com.preemptive.dasho.ClassReferenceCollector2;
import com.preemptive.dasho.FileUtils;
import com.preemptive.dasho.JarManifestAnalyzer;
import com.preemptive.dasho.JarProcessor;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.jar.JarEntry;

public class JmodFileArchive
extends JarManifestAnalyzer {
    private boolean jmod;

    public JmodFileArchive(File param1, ClassMemberRegistry param2) throws IOException {
        super(param1, FileUtils.hasFileNameExtension(param1, ".jmod"), param2);
    }

    public JmodFileArchive(String param1, ClassMemberRegistry param2) {
        super(param1, param2);
    }

    public JmodFileArchive(String param1, InputStream param2, ClassMemberRegistry param3) throws IOException {
        super(param1, param2, param3);
    }

    public void markJmod() {
        this.jmod = true;
    }

    @Override
    public boolean isExpandEntities() {
        return this.jmod;
    }

    @Override
    public void readEntries() throws IOException {
        this.normalize();
        this.readEntries(new JarProcessor(){

            @Override
            public void beginEntries(String param1) {
                JmodFileArchive.this.setSystemId(param1);
            }

            @Override
            public void processEntry(JarEntry param1) throws IOException {
                if (param1.isDirectory()) {
                    return;
                }
                String v2 = param1.getName().toLowerCase();
                if (v2.endsWith(".class")) {
                    JmodFileArchive.this.setEncoding(param1.getName());
                    JmodFileArchive jmodFileArchive = JmodFileArchive.this;
                    jmodFileArchive.visitEntry(param1, new ClassReferenceCollector2(jmodFileArchive, jmodFileArchive.classRegistry));
                    return;
                }
                if (v2.endsWith(".jad")) {
                    JmodFileArchive.this.collectResource(param1);
                    return;
                }
                if (v2.equals("androidmanifest.xml")) {
                    if (!JmodFileArchive.this.isSigned()) {
                        JmodFileArchive.this.collectService(param1);
                    }
                    return;
                }
                if (v2.startsWith("meta-inf/") && v2.endsWith(".tld")) {
                    JmodFileArchive.this.collectPackage(param1);
                    return;
                }
                if (v2.startsWith("meta-inf/tags/") && (v2.endsWith(".tag") || v2.endsWith(".tagx"))) {
                    JmodFileArchive.this.collectClass(param1);
                    return;
                }
                if (v2.equals("meta-inf/faces-config.xml")) {
                    return;
                }
                if (v2.endsWith(".hbm.xml")) {
                    JmodFileArchive.this.collectXml(param1);
                    return;
                }
                if (v2.endsWith(".xml")) {
                    if (!JmodFileArchive.this.isSigned()) {
                        JmodFileArchive.this.visitXmlEntry(param1);
                    }
                    return;
                }
                JmodFileArchive.this.collectEntry(param1);
            }
        });
        this.removeWhitespace();
    }
}

