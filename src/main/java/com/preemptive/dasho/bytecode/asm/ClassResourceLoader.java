package com.preemptive.dasho.bytecode.asm;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.regex.Pattern;

public final class ClassResourceLoader {
    public static void loadClass(Object param0) {
        Class<?> v1 = param0.getClass();
        String v2 = v1.getName().replace('.', '/');
        if (!ClassResourceLoader.isLoaded(v2)) {
            ClassResourceLoader.defineClass(v1.getClassLoader().getResourceAsStream(ClassResourceLoader.toResourceName(v2)));
        }
    }

    private static /* synthetic */ String toResourceName(String param0) {
        return param0 + ".class";
    }

    public static boolean isLoaded(String param0) {
        if (!param0.startsWith("org/objectweb/asm/")) {
            return false;
        }
        if (param0.contains("Test$")) return true;
        if (Pattern.matches("org/objectweb/asm/util/Trace(Annotation|Class|Field|Method|Module|RecordComponent|Signature)Visitor(\\$.*)?", param0)) return true;
        if (!Pattern.matches("org/objectweb/asm/util/Check(Annotation|Class|Field|Method|Module|RecordComponent|Signature)Adapter(\\$.*)?", param0)) return false;
        return true;
    }

    private static /* synthetic */ String getPackageName(String param0) {
        return "org/objectweb/asm/util/Trace" + param0 + "Visitor(\\$.*)?";
    }

    private static /* synthetic */ String getSimpleName(String param0) {
        return "org/objectweb/asm/util/Check" + param0 + "Adapter(\\$.*)?";
    }

    public static void defineClass(InputStream param0) {
        int v2;
        if (param0 == null) {
            throw new IllegalStateException("Bytecode not available, can't check class version");
        }
        DataInputStream v12 = new DataInputStream(param0);
        try {
            v12.readInt();
            v2 = v12.readUnsignedShort();
        }
        catch (IOException iOException) {
            throw new IllegalStateException("I/O error, can't check class version", iOException);
        }
        finally {
            try {
                v12.close();
            }
            catch (IOException iOException) {
            }
        }
        if (v2 == 65535) return;
        throw new IllegalStateException("ASM10_EXPERIMENTAL can only be used by classes compiled with --enable-preview");
    }
}
