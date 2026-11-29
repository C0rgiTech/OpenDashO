package org.objectweb.asm;

import com.preemptive.dasho.ClassResourceLoader;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.Attribute;
import org.objectweb.asm.TypePath;

public abstract class FieldVisitor {
    public final int api;
    public FieldVisitor fieldVisitor;

    public FieldVisitor(int param1) {
        this(param1, null);
    }

    public FieldVisitor(int param1, FieldVisitor param2) {
        if (param1 != 589824 && param1 != 524288 && param1 != 458752 && param1 != 393216 && param1 != 327680 && param1 != 262144 && param1 != 0x10A0000) {
            throw new IllegalArgumentException(FieldVisitor.formatUnsupportedApiMessage(param1));
        }
        if (param1 == 0x10A0000) {
            ClassResourceLoader.loadClass(this);
        }
        this.api = param1;
        this.fieldVisitor = param2;
    }

    private static /* synthetic */ String formatUnsupportedApiMessage(int param0) {
        return "Unsupported api " + param0;
    }

    public AnnotationVisitor visitAnnotation(String param1, boolean param2) {
        if (this.fieldVisitor != null) {
            return this.fieldVisitor.visitAnnotation(param1, param2);
        }
        return null;
    }

    public AnnotationVisitor visitTypeAnnotation(int param1, TypePath param2, String param3, boolean param4) {
        if (this.api < 327680) {
            throw new UnsupportedOperationException("This feature requires ASM5");
        }
        if (this.fieldVisitor == null) {
            return null;
        }
        return this.fieldVisitor.visitTypeAnnotation(param1, param2, param3, param4);
    }

    public void visitAttribute(Attribute param1) {
        if (this.fieldVisitor == null) {
            return;
        }
        this.fieldVisitor.visitAttribute(param1);
    }

    public void visitEnd() {
        if (this.fieldVisitor == null) {
            return;
        }
        this.fieldVisitor.visitEnd();
    }
}

