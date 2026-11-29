package com.preemptive.dasho.bytecode.asm;

import com.preemptive.dasho.bytecode.model.ClassInfo;
import com.preemptive.dasho.engine.ClassRepository;
import com.preemptive.exception.DashOException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;

/** Recomputes frames after transformations, using the output class hierarchy. */
public final class FrameFixer {
    private FrameFixer() { }

    public static byte[] fix(byte[] bytes) {
        return fix(bytes, null);
    }

    public static byte[] fix(byte[] bytes, ClassRepository repository) {
        ClassReader reader = new ClassReader(bytes);
        ClassWriter writer = new HierarchyClassWriter(repository);
        try {
            reader.accept(writer, 4 /* SKIP_FRAMES */);
        } catch (RuntimeException ex) {
            throw new IllegalStateException("Invalid transformed class " + reader.readClass(reader.header + 2, new char[reader.getMaxStringLength()]), ex);
        }
        return writer.toByteArray();
    }

    public static byte[] fix(ClassInfo type) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(4096);
        type.write(bytes);
        return fix(bytes.toByteArray());
    }

    private static final class HierarchyClassWriter extends ClassWriter {
        private final ClassRepository repository;

        HierarchyClassWriter(ClassRepository repository) {
            super(2 /* COMPUTE_FRAMES */);
            this.repository = repository;
        }

        @Override
        public String getCommonSuperClass(String left, String right) {
            if (left.equals(right)) { return left; }
            if (left.startsWith("[") || right.startsWith("[")) {
                if (!left.startsWith("[") || !right.startsWith("[")) {
                    String other = left.startsWith("[") ? right : left;
                    return other.equals("java/lang/Cloneable") || other.equals("java/io/Serializable")
                        ? other : "java/lang/Object";
                }
                String a = left.substring(1);
                String b = right.substring(1);
                if (a.length() == 1 || b.length() == 1) { return "java/lang/Object"; }
                String common = getCommonSuperClass(componentName(a), componentName(b));
                return "[" + (common.startsWith("[") ? common : "L" + common + ";");
            }
            if (repository == null) { return super.getCommonSuperClass(left, right); }
            try {
                ClassInfo a = repository.resolveClass(left);
                ClassInfo b = repository.resolveClass(right);
                return a.findCommonSuperclass(b, repository, false).getResolvedRef().getInternalName();
            } catch (DashOException ex) {
                throw new IllegalStateException("Cannot compute frames for " + left + " and " + right, ex);
            }
        }

        private static String componentName(String descriptor) {
            return descriptor.startsWith("L") ? descriptor.substring(1, descriptor.length() - 1) : descriptor;
        }
    }
}
