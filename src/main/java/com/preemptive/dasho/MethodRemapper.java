package com.preemptive.dasho;

import com.preemptive.dasho.AbstractNameRemapper;
import com.preemptive.dasho.AnnotationValueCopier;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.TypePath;

public class MethodRemapper
extends MethodVisitor {
    public final AbstractNameRemapper remapper;

    public MethodRemapper(int param1, MethodVisitor param2, AbstractNameRemapper param3) {
        super(param1, param2);
        this.remapper = param3;
    }

    public AnnotationVisitor visitAnnotationDefault() {
        AnnotationVisitor v1 = super.visitAnnotationDefault();
        return v1 == null ? v1 : this.wrapAnnotationVisitorForDescriptor(null, v1);
    }

    public AnnotationVisitor visitAnnotation(String param1, boolean param2) {
        AnnotationVisitor annotationVisitor;
        AnnotationVisitor v3 = super.visitAnnotation(this.remapper.remapFieldName(param1), param2);
        if (v3 == null) {
            annotationVisitor = v3;
            return annotationVisitor;
        }
        annotationVisitor = this.wrapAnnotationVisitorForDescriptor(param1, v3);
        return annotationVisitor;
    }

    public AnnotationVisitor visitTypeAnnotation(int param1, TypePath param2, String param3, boolean param4) {
        AnnotationVisitor annotationVisitor;
        AnnotationVisitor v5 = super.visitTypeAnnotation(param1, param2, this.remapper.remapFieldName(param3), param4);
        if (v5 == null) {
            annotationVisitor = v5;
            return annotationVisitor;
        }
        annotationVisitor = this.wrapAnnotationVisitorForDescriptor(param3, v5);
        return annotationVisitor;
    }

    public AnnotationVisitor visitParameterAnnotation(int param1, String param2, boolean param3) {
        AnnotationVisitor annotationVisitor;
        AnnotationVisitor v4 = super.visitParameterAnnotation(param1, this.remapper.remapFieldName(param2), param3);
        if (v4 == null) {
            annotationVisitor = v4;
            return annotationVisitor;
        }
        annotationVisitor = this.wrapAnnotationVisitorForDescriptor(param2, v4);
        return annotationVisitor;
    }

    public void visitFrame(int param1, int param2, Object[] param3, int param4, Object[] param5) {
        super.visitFrame(param1, param2, this.remapFrameTypes(param2, param3), param4, this.remapFrameTypes(param4, param5));
    }

    private final Object[] remapFrameTypes(int param1, Object[] param2) {
        Object[] objectArray;
        if (param2 == null) {
            return param2;
        }
        Object[] v3 = null;
        int v4 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v4;
            }
            if (v4 >= param1) break;
            if (!(param2[v4] instanceof String)) continue;
            if (v3 == null) {
                v3 = new Object[param1];
                System.arraycopy(param2, 0, v3, 0, param1);
            }
            v3[v4] = this.remapper.remapMethodName((String)param2[v4]);
        }
        if (v3 != null) {
            objectArray = v3;
            return objectArray;
        }
        objectArray = param2;
        return objectArray;
    }

    public void invokeInterface(int param1, String param2, String param3, String param4) {
        super.invokeInterface(param1, this.remapper.remapMethodName(param2), this.remapper.remapHandle(param2, param3, param4), this.remapper.remapFieldName(param4));
    }

    public void visitMethodInsn(int param1, String param2, String param3, String param4, boolean param5) {
        if (this.api < 327680 && (param1 & 0x100) == 0) {
            super.visitMethodInsn(param1, param2, param3, param4, param5);
            return;
        }
        super.visitMethodInsn(param1, this.remapper.remapMethodName(param2), this.remapper.remapFieldDescriptor(param2, param3, param4), this.remapper.remapDescriptor(param4), param5);
    }

    public void visitInvokeDynamicInsn(String param1, String param2, Handle param3, Object ... param4) {
        String v5 = this.remapper.classLoader == 0 ? this.remapper.remapPackageName(param1, param2) : this.remapper.remapInvokeDynamic(param1, param2, param3, param4);
        Object[] v6 = new Object[param4.length];
        for (int v7 = 0; v7 < param4.length; ++v7) {
            v6[v7] = this.remapper.remapValue(param4[v7]);
        }
        super.visitInvokeDynamicInsn(v5, this.remapper.remapDescriptor(param2), (Handle)this.remapper.remapValue(param3), v6);
    }

    public void visitTypeInsn(int param1, String param2) {
        super.visitTypeInsn(param1, this.remapper.remapMethodName(param2));
    }

    public void visitLdcInsn(Object param1) {
        super.visitLdcInsn(this.remapper.remapValue(param1));
    }

    public void visitMultiANewArrayInsn(String param1, int param2) {
        super.visitMultiANewArrayInsn(this.remapper.remapFieldName(param1), param2);
    }

    public AnnotationVisitor visitInsnAnnotation(int param1, TypePath param2, String param3, boolean param4) {
        AnnotationVisitor v5 = super.visitInsnAnnotation(param1, param2, this.remapper.remapFieldName(param3), param4);
        return v5 == null ? v5 : this.wrapAnnotationVisitorForDescriptor(param3, v5);
    }

    public void visitTryCatchBlock(Label param1, Label param2, Label param3, String param4) {
        super.visitTryCatchBlock(param1, param2, param3, param4 == null ? null : this.remapper.remapMethodName(param4));
    }

    public AnnotationVisitor visitTryCatchAnnotation(int param1, TypePath param2, String param3, boolean param4) {
        AnnotationVisitor annotationVisitor;
        AnnotationVisitor v5 = super.visitTryCatchAnnotation(param1, param2, this.remapper.remapFieldName(param3), param4);
        if (v5 == null) {
            annotationVisitor = v5;
            return annotationVisitor;
        }
        annotationVisitor = this.wrapAnnotationVisitorForDescriptor(param3, v5);
        return annotationVisitor;
    }

    public void visitLocalVariable(String param1, String param2, String param3, Label param4, Label param5, int param6) {
        super.visitLocalVariable(param1, this.remapper.remapFieldName(param2), this.remapper.remapSignature(param3, true), param4, param5, param6);
    }

    public AnnotationVisitor visitLocalVariableAnnotation(int param1, TypePath param2, Label[] param3, Label[] param4, int[] param5, String param6, boolean param7) {
        AnnotationVisitor v8 = super.visitLocalVariableAnnotation(param1, param2, param3, param4, param5, this.remapper.remapFieldName(param6), param7);
        return v8 == null ? v8 : this.wrapAnnotationVisitorForDescriptor(param6, v8);
    }

    @Deprecated
    public AnnotationVisitor wrapAnnotationVisitor(AnnotationVisitor param1) {
        return new AnnotationValueCopier(this.api, null, param1, this.remapper);
    }

    public AnnotationVisitor wrapAnnotationVisitorForDescriptor(String param1, AnnotationVisitor param2) {
        return new AnnotationValueCopier(this.api, param1, param2, this.remapper).unwrap(this.wrapAnnotationVisitor(param2));
    }
}

