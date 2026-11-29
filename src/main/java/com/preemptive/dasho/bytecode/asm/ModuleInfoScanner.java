package com.preemptive.dasho.bytecode.asm;

import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.bytecode.model.ClassReferenceImpl;
import com.preemptive.dasho.support.io.StreamUtils;
import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.ModuleVisitor;

public class ModuleInfoScanner {
    private final ClassReferenceImpl jarFile;
    private String pendingModuleName;
    private List<String> moduleNames = new ArrayList<String>();

    public List<String> getModuleNames() {
        return this.moduleNames;
    }

    public ModuleInfoScanner(ClassReferenceImpl param1) {
        this.jarFile = param1;
    }

    public Path getModuleInfoPath() {
        Path v1 = this.jarFile.getClassNode().getFile().toPath();
        if (v1.getFileName().toString().endsWith(".jar")) {
            return v1;
        }
        String v2 = v1.toAbsolutePath().toString() + "/module-info.class";
        Path v3 = Paths.get(v2, new String[0]);
        return v3;
    }

    public Path getJarPath() {
        Path v1 = this.jarFile.getClassNode().getFile().toPath();
        return v1;
    }

    public boolean containsModule(ClassInfo param1) {
        String v2 = param1.getSignature();
        for (String v4 : this.getModuleNames()) {
            if (!v4.contains(v2)) continue;
            return true;
        }
        return false;
    }

    public void scanModules() throws IOException {
        Path v1 = this.getModuleInfoPath();
        File v2 = v1.toFile();
        byte[] v3 = new byte[(int)v2.length()];
        if (v2.getName().endsWith(".jar")) {
            ZipFile v42 = new ZipFile(v1.toAbsolutePath().toString());
            java.util.Enumeration<? extends ZipEntry> v5 = v42.entries();
            while (v5.hasMoreElements()) {
                ZipEntry v6 = v5.nextElement();
                if (!v6.getName().equals("module-info.class")) continue;
                InputStream v7 = v42.getInputStream(v6);
                v3 = StreamUtils.toByteArray(v7);
                break;
            }
        } else {
            InputStream v42 = Files.newInputStream(v1, new OpenOption[0]);
            DataInputStream v5 = new DataInputStream(v42);
            v3 = new byte[(int)v2.length()];
            v5.readFully(v3);
        }
        try {
            ClassReader v42 = new ClassReader(v3);
            ClassWriter v5 = new ClassWriter(0);
            ClassVisitor v6 = new ClassVisitor(589824, v5) {

                @Override
                public ModuleVisitor visitModule(String param1, int param2, String param3) {
                    return new ModuleVisitor(this.api, super.visitModule(param1, param2, param3)) {

                        @Override
                        public void visitMainClass(String param1) {
                            super.visitMainClass(param1);
                        }

                        @Override
                        public void visitPackage(String param1) {
                            super.visitPackage(param1);
                        }

                        @Override
                        public void visitRequire(String param1, int param2, String param3) {
                            super.visitRequire(param1, param2, null);
                        }

                        @Override
                        public void visitExport(String param1, int param2, String ... param3) {
                            super.visitExport(param1, param2, null);
                            ModuleInfoScanner.this.moduleNames.add(param1);
                        }

                        @Override
                        public void visitOpen(String param1, int param2, String ... param3) {
                            super.visitOpen(param1, param2, null);
                        }

                        @Override
                        public void visitUse(String param1) {
                            super.visitUse(param1);
                        }

                        @Override
                        public void visitProvide(String param1, String ... param2) {
                            super.visitProvide(param1, param2);
                        }

                        @Override
                        public void visitEnd() {
                            super.visitEnd();
                        }
                    };
                }
            };
            v42.accept(v6, null, 0);
            return;
        }
        catch (Exception var42) {
            var42.printStackTrace();
            throw new RuntimeException(var42);
        }
    }

    public void setModuleName(String param1) {
        this.pendingModuleName = param1;
    }

    public boolean equals(Object param1) {
        if (this == param1) {
            return true;
        }
        if (param1 == null || this.getClass() != param1.getClass()) {
            return false;
        }
        ModuleInfoScanner v2 = (ModuleInfoScanner)param1;
        return this.pendingModuleName.equals(v2.pendingModuleName);
    }

    public int hashCode() {
        return Objects.hash(this.pendingModuleName);
    }
}
