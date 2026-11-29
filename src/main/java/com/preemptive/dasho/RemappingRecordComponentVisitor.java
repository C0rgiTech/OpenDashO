package com.preemptive.dasho;

import com.preemptive.dasho.AbstractNameRemapper;
import com.preemptive.dasho.AnnotationValueCopier;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.RecordComponentVisitor;
import org.objectweb.asm.TypePath;

public class RemappingRecordComponentVisitor
extends RecordComponentVisitor {
    public final AbstractNameRemapper remapper;

    public RemappingRecordComponentVisitor(int param1, RecordComponentVisitor param2, AbstractNameRemapper param3) {
        super(param1, param2);
        this.remapper = param3;
    }

    public AnnotationVisitor visitAnnotation(String param1, boolean param2) {
        AnnotationVisitor v3 = super.visitAnnotation(this.remapper.remapFieldName(param1), param2);
        if (v3 == null) {
            return null;
        }
        AnnotationVisitor annotationVisitor = this.createAnnotationVisitor(param1, v3);
        return annotationVisitor;
    }

    public AnnotationVisitor visitTypeAnnotation(int param1, TypePath param2, String param3, boolean param4) {
        AnnotationVisitor v5 = super.visitTypeAnnotation(param1, param2, this.remapper.remapFieldName(param3), param4);
        if (v5 == null) {
            return null;
        }
        AnnotationVisitor annotationVisitor = this.createAnnotationVisitor(param3, v5);
        return annotationVisitor;
    }

    @Deprecated
    public AnnotationVisitor visitAnnotationDefault(AnnotationVisitor param1) {
        return new AnnotationValueCopier(this.api, null, param1, this.remapper);
    }

    public AnnotationVisitor createAnnotationVisitor(String param1, AnnotationVisitor param2) {
        return new AnnotationValueCopier(this.api, param1, param2, this.remapper).unwrap(this.visitAnnotationDefault(param2));
    }
}

