package com.preemptive.dasho.support.io;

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

    public static void extractEntry(File archive, String destination, String classPrefix) throws IOException {
        java.nio.file.Path root = Paths.get(destination).toAbsolutePath().normalize();
        String prefix = classPrefix.replace('\\', '/');
        try (JarFile jar = new JarFile(archive)) {
            for (JarEntry entry : jar.stream().toList()) {
                if (entry.isDirectory() || entry.getName().startsWith(prefix) && entry.getName().endsWith(".class")) { continue; }
                java.nio.file.Path target = root.resolve(entry.getName()).normalize();
                if (!target.startsWith(root)) { throw new IOException("Archive entry escapes destination: " + entry.getName()); }
                Files.createDirectories(target.getParent());
                try (InputStream data = jar.getInputStream(entry)) {
                    Files.copy(data, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    public static interface JarEntryVisitor {
        public void visit(JarEntry var1);
    }
}
