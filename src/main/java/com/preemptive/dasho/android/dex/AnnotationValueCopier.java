package com.preemptive.dasho.android.dex;

import com.preemptive.dasho.bytecode.asm.AbstractNameRemapper;
import org.objectweb.asm.AnnotationVisitor;

public class AnnotationValueCopier
extends AnnotationVisitor {
    public final String annotationDescriptor;
    public final AbstractNameRemapper targetVisitor;

    public AnnotationValueCopier(int param1, String param2, AnnotationVisitor param3, AbstractNameRemapper param4) {
        super(param1, param3);
        this.annotationDescriptor = param2;
        this.targetVisitor = param4;
    }

    public void visit(String param1, Object param2) {
        super.visit(this.normalizeDescriptor(param1), this.targetVisitor.remapValue(param2));
    }

    public void visitEnum(String param1, String param2, String param3) {
        super.visitEnum(this.normalizeDescriptor(param1), this.targetVisitor.remapFieldName(param2), param3);
    }

    public AnnotationVisitor visitAnnotation(String param1, String param2) {
        AnnotationVisitor annotationVisitor;
        AnnotationVisitor v3 = super.visitAnnotation(this.normalizeDescriptor(param1), this.targetVisitor.remapFieldName(param2));
        if (v3 == null) {
            return null;
        }
        if (v3 == this.delegate) {
            annotationVisitor = this;
            return annotationVisitor;
        }
        annotationVisitor = this.copyNamedValues(param2, v3);
        return annotationVisitor;
    }

    public AnnotationVisitor visitArray(String param1) {
        AnnotationVisitor v2 = super.visitArray(this.normalizeDescriptor(param1));
        if (v2 == null) {
            return null;
        }
        return v2 == this.delegate ? this : this.copyNamedValues(null, v2);
    }

    @Deprecated
    public AnnotationVisitor copyArrayValues(AnnotationVisitor param1) {
        return new AnnotationValueCopier(this.apiVersion, null, param1, this.targetVisitor);
    }

    public AnnotationVisitor copyNamedValues(String param1, AnnotationVisitor param2) {
        return new AnnotationValueCopier(this.apiVersion, param1, param2, this.targetVisitor).unwrap(this.copyArrayValues(param2));
    }

    public final AnnotationVisitor unwrap(AnnotationVisitor param1) {
        if (param1.getClass() == this.getClass()) {
            AnnotationValueCopier v2 = (AnnotationValueCopier)param1;
            if (v2.apiVersion == this.apiVersion && v2.delegate == this.delegate && v2.targetVisitor == this.targetVisitor) {
                return this;
            }
        }
        return param1;
    }

    private final String normalizeDescriptor(String param1) {
        if (this.annotationDescriptor == null) {
            return param1;
        }
        return this.targetVisitor.remapInnerClassName(this.annotationDescriptor, param1);
    }
}
