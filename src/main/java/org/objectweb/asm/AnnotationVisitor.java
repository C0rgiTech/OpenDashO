package org.objectweb.asm;

import com.preemptive.dasho.bytecode.asm.ClassResourceLoader;

public abstract class AnnotationVisitor {
    public final int apiVersion;
    public AnnotationVisitor delegate;

    public AnnotationVisitor(int param1) {
        this(param1, null);
    }

    public AnnotationVisitor(int param1, AnnotationVisitor param2) {
        if (param1 != 589824 && param1 != 524288 && param1 != 458752 && param1 != 393216 && param1 != 327680 && param1 != 262144 && param1 != 0x10A0000) {
            throw new IllegalArgumentException(AnnotationVisitor.access$unsupportedApi(param1));
        }
        if (param1 == 0x10A0000) {
            ClassResourceLoader.loadClass(this);
        }
        this.apiVersion = param1;
        this.delegate = param2;
    }

    private static /* synthetic */ String access$unsupportedApi(int param0) {
        return "Unsupported api " + param0;
    }

    public void visit(String param1, Object param2) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visit(param1, param2);
    }

    public void visitEnum(String param1, String param2, String param3) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitEnum(param1, param2, param3);
    }

    public AnnotationVisitor visitAnnotation(String param1, String param2) {
        if (this.delegate != null) {
            return this.delegate.visitAnnotation(param1, param2);
        }
        return null;
    }

    public AnnotationVisitor visitArray(String param1) {
        if (this.delegate != null) {
            return this.delegate.visitArray(param1);
        }
        return null;
    }

    public void visitEnd() {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitEnd();
    }
}

