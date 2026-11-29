package org.objectweb.asm;

import com.preemptive.dasho.ClassResourceLoader;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.Attribute;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.ModuleVisitor;
import org.objectweb.asm.RecordComponentVisitor;
import org.objectweb.asm.TypePath;

public abstract class ClassVisitor {
    public final int api;
    public ClassVisitor delegate;

    public ClassVisitor(int param1) {
        this(param1, null);
    }

    public ClassVisitor(int param1, ClassVisitor param2) {
        if (param1 != 589824 && param1 != 524288 && param1 != 458752 && param1 != 393216 && param1 != 327680 && param1 != 262144 && param1 != 0x10A0000) {
            throw new IllegalArgumentException(ClassVisitor.unsupportedApiMessage(param1));
        }
        if (param1 == 0x10A0000) {
            ClassResourceLoader.loadClass(this);
        }
        this.api = param1;
        this.delegate = param2;
    }

    private static /* synthetic */ String unsupportedApiMessage(int param0) {
        return "Unsupported api " + param0;
    }

    public void visit(int param1, int param2, String param3, String param4, String param5, String[] param6) {
        if (this.api < 524288 && (param2 & 0x10000) != 0) {
            throw new UnsupportedOperationException("Records requires ASM8");
        }
        if (this.delegate == null) return;
        this.delegate.visit(param1, param2, param3, param4, param5, param6);
    }

    public void visitSource(String param1, String param2) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitSource(param1, param2);
    }

    public ModuleVisitor visitModule(String param1, int param2, String param3) {
        if (this.api < 393216) {
            throw new UnsupportedOperationException("Module requires ASM6");
        }
        if (this.delegate == null) {
            return null;
        }
        return this.delegate.visitModule(param1, param2, param3);
    }

    public void visitInnerClass(String param1) {
        if (this.api < 458752) {
            throw new UnsupportedOperationException("NestHost requires ASM7");
        }
        if (this.delegate != null) {
            this.delegate.visitInnerClass(param1);
        }
    }

    public void visitAnnotationDefault(String param1, String param2, String param3) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitAnnotationDefault(param1, param2, param3);
    }

    public AnnotationVisitor visitAnnotation(String param1, boolean param2) {
        if (this.delegate != null) {
            return this.delegate.visitAnnotation(param1, param2);
        }
        return null;
    }

    public AnnotationVisitor visitTypeAnnotation(int param1, TypePath param2, String param3, boolean param4) {
        if (this.api < 327680) {
            throw new UnsupportedOperationException("TypeAnnotation requires ASM5");
        }
        if (this.delegate == null) {
            return null;
        }
        return this.delegate.visitTypeAnnotation(param1, param2, param3, param4);
    }

    public void visitAttribute(Attribute param1) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitAttribute(param1);
    }

    public void visitOuterClass(String param1) {
        if (this.api < 458752) {
            throw new UnsupportedOperationException("NestMember requires ASM7");
        }
        if (this.delegate == null) return;
        this.delegate.visitOuterClass(param1);
    }

    public void visitEnd(String param1) {
        if (this.api < 589824) {
            throw new UnsupportedOperationException("PermittedSubclasses requires ASM9");
        }
        if (this.delegate == null) return;
        this.delegate.visitEnd(param1);
    }

    public void visitParameter(String param1, String param2, String param3, int param4) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitParameter(param1, param2, param3, param4);
    }

    public RecordComponentVisitor visitRecordComponent(String param1, String param2, String param3) {
        if (this.api < 524288) {
            throw new UnsupportedOperationException("Record requires ASM8");
        }
        if (this.delegate != null) {
            return this.delegate.visitRecordComponent(param1, param2, param3);
        }
        return null;
    }

    public FieldVisitor visitField(int param1, String param2, String param3, String param4, Object param5) {
        if (this.delegate != null) {
            return this.delegate.visitField(param1, param2, param3, param4, param5);
        }
        return null;
    }

    public MethodVisitor visitMethod(int param1, String param2, String param3, String param4, String[] param5) {
        if (this.delegate != null) {
            return this.delegate.visitMethod(param1, param2, param3, param4, param5);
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

