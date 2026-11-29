package com.preemptive.dasho;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class JarExtractor {
    public static void extract(File param0, String param1, JarEntryVisitor param2) throws IOException {
        if (param0.isDirectory()) {
            return;
        }
        JarFile v3 = new JarFile(param0);
        Enumeration<JarEntry> v4 = v3.entries();
        while (v4.hasMoreElements()) {
            JarEntry v5 = v4.nextElement();
            if (param2 != null) {
                param2.visit(v5);
            }
            File v6 = new File(param1, v5.getName());
            if (!v6.exists()) {
                v6.getParentFile().mkdirs();
                v6 = new File(param1, v5.getName());
            }
            if (v5.isDirectory()) {
                continue;
            }
            InputStream v7 = v3.getInputStream(v5);
            Files.copy(v7, Paths.get(param1, new String[0]).resolve(v5.getName()).normalize(), StandardCopyOption.REPLACE_EXISTING);
            v7.close();
        }
        v3.close();
    }

    public static void extractEntry(File param0, String param1, String param2) throws IOException {
        JarFile v3 = new JarFile(param0);
        Enumeration<JarEntry> v4 = v3.entries();
        while (v4.hasMoreElements()) {
            JarEntry v5 = v4.nextElement();
            File v6 = new File(param1, v5.getName());
            if (!v6.exists()) {
                v6.getParentFile().mkdirs();
                v6 = new File(param1, v5.getName());
            }
            if (v5.isDirectory() || v6.getName().endsWith(".class") && v6.getAbsolutePath().replace("\\", "/").contains(param2.replace("\\", "/"))) continue;
            InputStream v7 = v3.getInputStream(v5);
            Files.copy(v7, Paths.get(param1, new String[0]).resolve(v5.getName()).normalize(), StandardCopyOption.REPLACE_EXISTING);
            v7.close();
        }
        return;
    }

    public static interface JarEntryVisitor {
        public void visit(JarEntry var1);
    }
}

