package org.objectweb.asm;

import com.preemptive.dasho.ClassResourceLoader;
import com.preemptive.dasho.InvokeDynamicEntry;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.Attribute;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.Type;
import org.objectweb.asm.TypePath;

public abstract class MethodVisitor {
    public final int api;
    public MethodVisitor delegate;

    public MethodVisitor(int param1) {
        this(param1, null);
    }

    public MethodVisitor(int param1, MethodVisitor param2) {
        if (param1 != 589824 && param1 != 524288 && param1 != 458752 && param1 != 393216 && param1 != 327680 && param1 != 262144 && param1 != 0x10A0000) {
            throw new IllegalArgumentException(MethodVisitor.apiErrorMessage(param1));
        }
        if (param1 == 0x10A0000) {
            ClassResourceLoader.loadClass(this);
        }
        this.api = param1;
        this.delegate = param2;
    }

    private static /* synthetic */ String apiErrorMessage(int param0) {
        return "Unsupported api " + param0;
    }

    public void visitParameter(String param1, int param2) {
        if (this.api < 327680) {
            throw new UnsupportedOperationException("This feature requires ASM5");
        }
        if (this.delegate != null) {
            this.delegate.visitParameter(param1, param2);
        }
    }

    public AnnotationVisitor visitAnnotationDefault() {
        if (this.delegate != null) {
            return this.delegate.visitAnnotationDefault();
        }
        return null;
    }

    public AnnotationVisitor visitAnnotation(String param1, boolean param2) {
        if (this.delegate != null) {
            return this.delegate.visitAnnotation(param1, param2);
        }
        return null;
    }

    public AnnotationVisitor visitTypeAnnotation(int param1, TypePath param2, String param3, boolean param4) {
        if (this.api < 327680) {
            throw new UnsupportedOperationException("This feature requires ASM5");
        }
        if (this.delegate != null) {
            return this.delegate.visitTypeAnnotation(param1, param2, param3, param4);
        }
        return null;
    }

    public void visitAnnotableParameterCount(int param1, boolean param2) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitAnnotableParameterCount(param1, param2);
    }

    public AnnotationVisitor visitParameterAnnotation(int param1, String param2, boolean param3) {
        if (this.delegate != null) {
            return this.delegate.visitParameterAnnotation(param1, param2, param3);
        }
        return null;
    }

    public void visitAttribute(Attribute param1) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitAttribute(param1);
    }

    public void endMethod() {
        if (this.delegate == null) {
            return;
        }
        this.delegate.endMethod();
    }

    public void visitFrame(int param1, int param2, Object[] param3, int param4, Object[] param5) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitFrame(param1, param2, param3, param4, param5);
    }

    public void visitVarInsn(int param1) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitVarInsn(param1);
    }

    public void visitVariable(int param1, int param2) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitVariable(param1, param2);
    }

    public void visitVarInsn(int param1, int param2) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitVarInsn(param1, param2);
    }

    public void visitTypeInsn(int param1, String param2) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitTypeInsn(param1, param2);
    }

    public void invokeInterface(int param1, String param2, String param3, String param4) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.invokeInterface(param1, param2, param3, param4);
    }

    @Deprecated
    public void visitMethodInsn(int param1, String param2, String param3, String param4) {
        int v5 = param1 | (this.api < 327680 ? 256 : 0);
        this.visitMethodInsn(v5, param2, param3, param4, param1 == 185);
    }

    public void visitMethodInsn(int param1, String param2, String param3, String param4, boolean param5) {
        if (this.api < 327680 && (param1 & 0x100) == 0) {
        } else {
            if (this.delegate == null) return;
            this.delegate.visitMethodInsn(param1 & 0xFFFFFEFF, param2, param3, param4, param5);
            return;
        }
        if (param5 == (param1 == 185)) {
            this.visitMethodInsn(param1, param2, param3, param4);
            return;
        }
        throw new UnsupportedOperationException("INVOKESPECIAL/STATIC on interfaces requires ASM5");
    }

    public void visitInvokeDynamicInsn(String param1, String param2, Handle param3, Object ... param4) {
        if (this.api < 327680) {
            throw new UnsupportedOperationException("This feature requires ASM5");
        }
        if (this.delegate == null) return;
        this.delegate.visitInvokeDynamicInsn(param1, param2, param3, param4);
    }

    public void visitJumpInsn(int param1, Label param2) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitJumpInsn(param1, param2);
    }

    public void visitLabel(Label param1) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitLabel(param1);
    }

    public void visitLdcInsn(Object param1) {
        if (this.api < 327680) {
            if (param1 instanceof Handle) throw new UnsupportedOperationException("This feature requires ASM5");
            if (param1 instanceof Type && ((Type)param1).getEffectiveSort() == 11) {
                throw new UnsupportedOperationException("This feature requires ASM5");
            }
        }
        if (this.api >= 458752 || !(param1 instanceof InvokeDynamicEntry)) {
            if (this.delegate == null) return;
            this.delegate.visitLdcInsn(param1);
            return;
        }
        throw new UnsupportedOperationException("This feature requires ASM7");
    }

    public void visitIincInsn(int param1, int param2) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitIincInsn(param1, param2);
    }

    public void visitTableSwitchInsn(int param1, int param2, Label param3, Label ... param4) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitTableSwitchInsn(param1, param2, param3, param4);
    }

    public void visitLookupSwitchInsn(Label param1, int[] param2, Label[] param3) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitLookupSwitchInsn(param1, param2, param3);
    }

    public void visitMultiANewArrayInsn(String param1, int param2) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitMultiANewArrayInsn(param1, param2);
    }

    public AnnotationVisitor visitInsnAnnotation(int param1, TypePath param2, String param3, boolean param4) {
        if (this.api < 327680) {
            throw new UnsupportedOperationException("This feature requires ASM5");
        }
        if (this.delegate == null) {
            return null;
        }
        return this.delegate.visitInsnAnnotation(param1, param2, param3, param4);
    }

    public void visitTryCatchBlock(Label param1, Label param2, Label param3, String param4) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitTryCatchBlock(param1, param2, param3, param4);
    }

    public AnnotationVisitor visitTryCatchAnnotation(int param1, TypePath param2, String param3, boolean param4) {
        if (this.api < 327680) {
            throw new UnsupportedOperationException("This feature requires ASM5");
        }
        if (this.delegate == null) {
            return null;
        }
        return this.delegate.visitTryCatchAnnotation(param1, param2, param3, param4);
    }

    public void visitLocalVariable(String param1, String param2, String param3, Label param4, Label param5, int param6) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitLocalVariable(param1, param2, param3, param4, param5, param6);
    }

    public AnnotationVisitor visitLocalVariableAnnotation(int param1, TypePath param2, Label[] param3, Label[] param4, int[] param5, String param6, boolean param7) {
        if (this.api < 327680) {
            throw new UnsupportedOperationException("This feature requires ASM5");
        }
        if (this.delegate == null) {
            return null;
        }
        return this.delegate.visitLocalVariableAnnotation(param1, param2, param3, param4, param5, param6, param7);
    }

    public void visitLineNumber(int param1, Label param2) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitLineNumber(param1, param2);
    }

    public void visitMaxs(int param1, int param2) {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitMaxs(param1, param2);
    }

    public void visitMaxs() {
        if (this.delegate == null) {
            return;
        }
        this.delegate.visitMaxs();
    }
}

