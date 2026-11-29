package com.preemptive.dasho;

import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import com.preemptive.dasho.AbstractNameRemapper;
import com.preemptive.dasho.ClassAttributeWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;

public class LibraryPathFilter {
    private static final boolean USE_CACHE = false;

    private static boolean isLibraryPath(String param0) {
        boolean v1 = param0.startsWith("androidx/") || param0.startsWith("android/") || param0.startsWith("kotlin/") || param0.startsWith("kotlinx/") || param0.startsWith("java/") || param0.startsWith("javax/") || param0.startsWith("org/") || param0.startsWith("com/google/") || param0.startsWith("dalvik/");
        if (!v1) return v1;
        System.out.println("[JarLambdaRenamer] Skipping library class: " + param0);
        return v1;
    }

    /*
     * Rewrites lambda_<n> class names to lambda-<n> in the jar, skipping library classes.
     */
    public static void decompileTo(File param0, File param1) throws IOException {
        Map<String, String> v2 = new HashMap<String, String>();
        JarFile v3 = new JarFile(param0);

        try {
            Enumeration<JarEntry> v5 = v3.entries();

            while (v5.hasMoreElements()) {
                JarEntry v6 = v5.nextElement();
                String v7 = v6.getName();
                if (v7.endsWith(".class")) {
                    String v8 = v7.substring(0, v7.length() - 6);
                    if (isLibraryPath(v8)) {
                        continue;
                    }
                }

                String var222 = v7.replaceAll("lambda_(\\d+)", "lambda-$1");
                if (!v7.equals(var222) && v7.endsWith(".class")) {
                    String v9 = v7.substring(0, v7.length() - 6);
                    String v10 = var222.substring(0, var222.length() - 6);
                    v2.put(v9, v10);
                }
            }
        } finally {
            v3.close();
        }

        if (v2.isEmpty()) {
            System.out.println("[JarLambdaRenamer] No lambda renames needed, copying jar as-is");
            Files.copy(param0.toPath(), param1.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return;
        }

        System.out.println("[JarLambdaRenamer] Renaming " + v2.size() + " lambda classes (app classes only, libraries skipped)");
        JarFile var217 = new JarFile(param0);

        try {
            JarOutputStream var219 = new JarOutputStream(new FileOutputStream(param1));

            try {
                Enumeration<JarEntry> var221 = var217.entries();
                byte[] var223 = new byte[8192];
                int var224 = 0;
                int var225 = 0;
                AbstractNameRemapper v11 = new AbstractNameRemapper() {
                    @Override
                    public String remapClassName(String param1x) {
                        String v2x = v2.get(param1x);
                        return v2x != null ? v2x : param1x;
                    }
                };

                while (var221.hasMoreElements()) {
                    JarEntry v12 = var221.nextElement();
                    String v13 = v12.getName();
                    boolean v14 = false;
                    if (v13.endsWith(".class")) {
                        String v15 = v13.substring(0, v13.length() - 6);
                        v14 = isLibraryPath(v15);
                        if (v14) {
                            System.out.println("[JarLambdaRenamer] Skipping bytecode rewrite for library class: " + v15);
                        }
                    }

                    String var251 = v14 ? v13 : v13.replaceAll("lambda_(\\d+)", "lambda-$1");
                    JarEntry v16 = new JarEntry(var251);
                    var219.putNextEntry(v16);
                    if (v13.endsWith(".class") && !v2.isEmpty()) {
                        if (v14) {
                            ++var225;
                            copyStream(var217.getInputStream(v12), var219, var223);
                        } else {
                            ++var224;

                            try {
                                InputStream var229 = var217.getInputStream(v12);

                                try {
                                    byte[] var233 = readAll(var229);
                                    byte[] var234 = patchDecompiledBytes(var233, v11);
                                    var219.write(var234);
                                } finally {
                                    var229.close();
                                }
                            } catch (Exception var206) {
                                System.err.println("[JarLambdaRenamer] ERROR: Failed to rewrite " + v13 + ": " + var206.getClass().getName() + ": " + var206.getMessage());
                                var206.printStackTrace();
                                copyStream(var217.getInputStream(v12), var219, var223);
                            }
                        }
                    } else {
                        copyStream(var217.getInputStream(v12), var219, var223);
                    }

                    var219.closeEntry();
                }

                System.out.println("[JarLambdaRenamer] Bytecode rewriting: " + var224 + " app classes rewritten, " + var225 + " library classes skipped");
            } finally {
                var219.close();
            }
        } finally {
            var217.close();
        }
    }

    private static void copyStream(InputStream param0, JarOutputStream param1, byte[] param2) throws IOException {
        try {
            int v1;
            while ((v1 = param0.read(param2)) > 0) {
                param1.write(param2, 0, v1);
            }
        } finally {
            param0.close();
        }
    }

    private static byte[] patchDecompiledBytes(byte[] param0, AbstractNameRemapper param1) {
        ClassReader v2 = new ClassReader(param0);
        ClassWriter v3 = new ClassWriter(v2, 1);
        ClassAttributeWriter v4 = new ClassAttributeWriter(v3, param1);
        v2.accept(v4, 0);
        return v3.toByteArray();
    }

    private static byte[] readAll(InputStream param0) throws IOException {
        byte[] v1 = new byte[8192];
        ByteArrayOutputStream v2 = new ByteArrayOutputStream();
        int v3;
        while ((v3 = param0.read(v1)) != -1) {
            v2.write(v1, 0, v3);
        }
        return v2.toByteArray();
    }
}
