package com.preemptive.dasho.android;

import com.preemptive.dasho.bytecode.analysis.ClassMemberRegistry;
import com.preemptive.dasho.bytecode.asm.ClassReferenceCollector2;
import com.preemptive.dasho.support.io.JarManifestAnalyzer;
import com.preemptive.dasho.support.io.JarProcessor;
import java.io.File;
import java.io.IOException;
import java.util.jar.JarEntry;
import java.util.jar.Manifest;

public class ManifestProcessingTask
extends JarManifestAnalyzer {
    public ManifestProcessingTask(File param1, ClassMemberRegistry param2) throws IOException {
        super(param1, false, param2);
        this.setValidating(true);
    }

    @Override
    public void readEntries() throws IOException {
        this.normalize();
        this.readEntries(new JarProcessor(){

            @Override
            public void beginEntries(String param1) {
                ManifestProcessingTask.this.setSystemId(param1);
                Manifest v2 = this.getManifest();
                if (v2 != null) {
                    ManifestProcessingTask.this.hasMainMethod(v2);
                    ManifestProcessingTask.this.hasPremainMethod(v2);
                    ManifestProcessingTask.this.hasAgentMainMethod(v2);
                    ManifestProcessingTask.this.hasServerMainMethod(v2);
                    ManifestProcessingTask.this.hasClassPathAttribute(v2);
                    ManifestProcessingTask.this.hasBootClassPathAttribute(v2);
                    ManifestProcessingTask.this.hasEndorsedDirectory(v2);
                }
            }

            @Override
            public void processEntry(JarEntry param1) throws IOException {
                if (param1.isDirectory()) {
                    return;
                }
                String v2 = param1.getName().toLowerCase();
                if (v2.endsWith(".class")) {
                    ManifestProcessingTask manifestProcessingTask = ManifestProcessingTask.this;
                    ManifestProcessingTask.this.visitEntry(param1, new ClassReferenceCollector2(manifestProcessingTask, manifestProcessingTask.classRegistry));
                    return;
                }
                if (v2.endsWith(".jad")) {
                    ManifestProcessingTask.this.collectResource(param1);
                    return;
                }
                if (v2.equals("androidmanifest.xml")) {
                    ManifestProcessingTask.this.collectService(param1);
                    return;
                }
                if (v2.startsWith("meta-inf/") && v2.endsWith(".tld")) {
                    ManifestProcessingTask.this.collectPackage(param1);
                    return;
                }
                if (v2.startsWith("meta-inf/tags/") && (v2.endsWith(".tag") || v2.endsWith(".tagx"))) {
                    ManifestProcessingTask.this.collectClass(param1);
                    return;
                }
                if (v2.endsWith(".hbm.xml")) {
                    ManifestProcessingTask.this.collectXml(param1);
                    return;
                }
                if (v2.endsWith(".xml")) {
                    if (!ManifestProcessingTask.this.isSigned()) {
                        ManifestProcessingTask.this.visitXmlEntry(param1);
                    }
                    return;
                }
            }
        });
        this.analyze();
        this.removeWhitespace();
    }
}
