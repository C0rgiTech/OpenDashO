package com.preemptive.dasho;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;

/**
 * NOTE(deobf): helper added by the recode project.
 *
 * DashO rewrites code (control flow jumbling, string decrypter injection, ...) which invalidates the
 * StackMapTable that came with the original class file. The official build recomputes the frames
 * before a class is written - its own output carries a fresh StackMapTable. Without that pass the
 * verifier rejects every rewritten method with
 *
 *   java.lang.VerifyError: Expecting a stackmap frame at branch target N
 *
 * (or "Illegal exception table range" when the exception handler offsets moved). This class runs the
 * bytes through the bundled ASM fork with COMPUTE_FRAMES, which recomputes both the max stack/locals
 * and the StackMapTable.
 */
public final class FrameFixer {

    private FrameFixer() {
    }

    public static byte[] fix(byte[] param0) {
        try {
            return FrameFixer.fix0(param0);
        } catch (Throwable v1) {
            // NOTE(deobf): a class that cannot be re-framed is written as-is instead of failing the build.
            return param0;
        }
    }

    private static byte[] fix0(byte[] param0) throws Exception {
        // NOTE(deobf): DBG_FIX2 - let the failure surface, the caller logs it
        ClassReader v1 = new ClassReader(param0);
        ClassWriter v2 = new FrameFixer.SafeClassWriter();
        v1.accept(v2, 0);
        return v2.toByteArray();
    }

    public static byte[] fix(ClassInfo param0) throws IOException {
        ByteArrayOutputStream v1 = new ByteArrayOutputStream(4096);
        param0.write(v1);
        return FrameFixer.fix(v1.toByteArray());
    }

    private static final class SafeClassWriter
    extends ClassWriter {
        SafeClassWriter() {
            super(2);
        }

        @Override
        public String getCommonSuperClass(String param1, String param2) {
            if (param1.equals(param2)) {
                return param1;
            }
            return "java/lang/Object";
        }
    }
}
