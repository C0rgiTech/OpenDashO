package com.preemptive.dasho;

import com.preemptive.dasho.AbstractNameRemapper;
import com.preemptive.dasho.AnnotationValueCopier;
import com.preemptive.dasho.MethodRemapper;
import com.preemptive.dasho.PendingAttribute;
import com.preemptive.dasho.RemappingFieldVisitor;
import com.preemptive.dasho.RemappingModuleVisitor;
import com.preemptive.dasho.RemappingRecordComponentVisitor;
import java.util.List;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.Attribute;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.ModuleVisitor;
import org.objectweb.asm.RecordComponentVisitor;
import org.objectweb.asm.TypePath;

public class ClassAttributeWriter
extends ClassVisitor {
    public final AbstractNameRemapper classWriter;
    public String className;

    public ClassAttributeWriter(ClassVisitor param1, AbstractNameRemapper param2) {
        this(589824, param1, param2);
    }

    public ClassAttributeWriter(int param1, ClassVisitor param2, AbstractNameRemapper param3) {
        super(param1, param2);
        this.classWriter = param3;
    }

    public void visit(int param1, int param2, String param3, String param4, String param5, String[] param6) {
        this.className = param3;
        super.visit(param1, param2, this.classWriter.remapMethodName(param3), this.classWriter.remapSignature(param4, false), this.classWriter.remapMethodName(param5), param6 == null ? null : this.classWriter.remapExceptions(param6));
    }

    public ModuleVisitor visitModule(String param1, int param2, String param3) {
        ModuleVisitor v4 = super.visitModule(this.classWriter.remapLocalVariable(param1), param2, param3);
        if (v4 == null) {
            return null;
        }
        ModuleVisitor moduleVisitor = this.wrapModuleVisitor(v4);
        return moduleVisitor;
    }

    public AnnotationVisitor visitAnnotation(String param1, boolean param2) {
        AnnotationVisitor v3 = super.visitAnnotation(this.classWriter.remapFieldName(param1), param2);
        if (v3 == null) {
            return null;
        }
        AnnotationVisitor annotationVisitor = this.wrapAnnotationValue(param1, v3);
        return annotationVisitor;
    }

    public AnnotationVisitor visitTypeAnnotation(int param1, TypePath param2, String param3, boolean param4) {
        AnnotationVisitor v5 = super.visitTypeAnnotation(param1, param2, this.classWriter.remapFieldName(param3), param4);
        if (v5 == null) {
            return null;
        }
        AnnotationVisitor annotationVisitor = this.wrapAnnotationValue(param3, v5);
        return annotationVisitor;
    }

    public void visitAttribute(Attribute param1) {
        boolean bl = true;
        while (true) {
            int v4 = 0;
            List<String> v3 = null;
            block5: {
                block4: {
                    block3: {
                        if (!bl || (bl = false)) break block3;
                        if (!(param1 instanceof PendingAttribute)) break block4;
                        PendingAttribute v2 = (PendingAttribute)param1;
                        v3 = v2.pendingValues;
                        v4 = 0;
                    }
                    if (v4 < v3.size()) break block5;
                }
                super.visitAttribute(param1);
                return;
            }
            v3.set(v4, this.classWriter.remapLocalVariable(v3.get(v4)));
            ++v4;
        }
    }

    public RecordComponentVisitor visitRecordComponent(String param1, String param2, String param3) {
        RecordComponentVisitor v4 = super.visitRecordComponent(this.classWriter.remapAnnotationValue(this.className, param1, param2), this.classWriter.remapFieldName(param2), this.classWriter.remapSignature(param3, true));
        if (v4 == null) {
            return null;
        }
        RecordComponentVisitor recordComponentVisitor = this.wrapRecordComponentVisitor(v4);
        return recordComponentVisitor;
    }

    public FieldVisitor visitField(int param1, String param2, String param3, String param4, Object param5) {
        FieldVisitor v6 = super.visitField(param1, this.classWriter.remapHandle(this.className, param2, param3), this.classWriter.remapFieldName(param3), this.classWriter.remapSignature(param4, true), param5 == null ? null : this.classWriter.remapValue(param5));
        return v6 == null ? null : this.wrapFieldVisitor(v6);
    }

    public MethodVisitor visitMethod(int param1, String param2, String param3, String param4, String[] param5) {
        String v6 = this.classWriter.remapDescriptor(param3);
        MethodVisitor v7 = super.visitMethod(param1, this.classWriter.remapFieldDescriptor(this.className, param2, param3), v6, this.classWriter.remapSignature(param4, false), param5 == null ? null : this.classWriter.remapExceptions(param5));
        if (v7 == null) {
            return null;
        }
        MethodVisitor methodVisitor = this.wrapMethodVisitor(v7);
        return methodVisitor;
    }

    public void visitParameter(String param1, String param2, String param3, int param4) {
        super.visitParameter(this.classWriter.remapMethodName(param1), param2 == null ? null : this.classWriter.remapMethodName(param2), param3 == null ? null : this.classWriter.remapMethodDescriptor(param1, param2, param3), param4);
    }

    public void visitAnnotationDefault(String param1, String param2, String param3) {
        super.visitAnnotationDefault(this.classWriter.remapMethodName(param1), param2 == null ? null : this.classWriter.remapFieldDescriptor(param1, param2, param3), param3 == null ? null : this.classWriter.remapDescriptor(param3));
    }

    public void visitInnerClass(String param1) {
        super.visitInnerClass(this.classWriter.remapMethodName(param1));
    }

    public void visitOuterClass(String param1) {
        super.visitOuterClass(this.classWriter.remapMethodName(param1));
    }

    public void visitEnd(String param1) {
        super.visitEnd(this.classWriter.remapMethodName(param1));
    }

    public FieldVisitor wrapFieldVisitor(FieldVisitor param1) {
        return new RemappingFieldVisitor(this.api, param1, this.classWriter);
    }

    public MethodVisitor wrapMethodVisitor(MethodVisitor param1) {
        return new MethodRemapper(this.api, param1, this.classWriter);
    }

    @Deprecated
    public AnnotationVisitor wrapAnnotationVisitor(AnnotationVisitor param1) {
        return new AnnotationValueCopier(this.api, null, param1, this.classWriter);
    }

    public AnnotationVisitor wrapAnnotationValue(String param1, AnnotationVisitor param2) {
        return new AnnotationValueCopier(this.api, param1, param2, this.classWriter).unwrap(this.wrapAnnotationVisitor(param2));
    }

    public ModuleVisitor wrapModuleVisitor(ModuleVisitor param1) {
        return new RemappingModuleVisitor(this.api, param1, this.classWriter);
    }

    public RecordComponentVisitor wrapRecordComponentVisitor(RecordComponentVisitor param1) {
        return new RemappingRecordComponentVisitor(this.api, param1, this.classWriter);
    }
}

