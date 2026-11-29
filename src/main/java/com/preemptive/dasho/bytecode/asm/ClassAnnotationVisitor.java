package com.preemptive.dasho.bytecode.asm;

import com.preemptive.dasho.bytecode.model.ClassName;
import com.preemptive.dasho.project.rules.FeatureSettings;
import com.preemptive.dasho.engine.InstrumentationAnnotationRegistry;
import com.preemptive.dasho.project.rules.ScopeSymbolTable;
import com.preemptive.dasho.engine.TaskProgressReporter;
import org.objectweb.asm.AnnotationVisitor;

public class ClassAnnotationVisitor
extends AnnotationVisitor {
    private final FeatureSettings classModel;
    private final ClassName annotationName;
    private final boolean visible;
    private ScopeSymbolTable attribute = new InstrumentationAnnotationRegistry();
    private final AnnotationVisitor delegate;

    public ClassAnnotationVisitor(String param1, FeatureSettings param2, boolean param3, AnnotationVisitor param4) {
        super(589824);
        this.classModel = param2;
        this.annotationName = ClassName.fromDescriptor(param1);
        this.visible = param3;
        if (param3) {
            param2.setProperty(this.annotationName.getSimpleName(), "true");
            TaskProgressReporter.onOptimizationStart();
        }
        this.delegate = param4;
    }

    @Override
    public AnnotationVisitor visitAnnotation(String param1, String param2) {
        if (this.delegate == null) {
            return null;
        }
        AnnotationVisitor annotationVisitor = this.delegate.visitAnnotation(param1, param2);
        return annotationVisitor;
    }

    @Override
    public void visit(String param1, Object param2) {
        if (this.visible) {
            this.attribute.checkAnnotationProperty(param1, this.annotationName, param2);
            this.visitField(param1, param2);
        }
        if (this.delegate == null) {
            return;
        }
        this.delegate.visit(param1, param2);
    }

    @Override
    public AnnotationVisitor visitArray(String param1) {
        if (this.delegate == null) {
            return null;
        }
        AnnotationVisitor annotationVisitor = this.delegate.visitArray(param1);
        return annotationVisitor;
    }

    @Override
    public void visitEnd() {
        if (this.delegate != null) {
            this.delegate.visitEnd();
        }
    }

    @Override
    public void visitEnum(String param1, String param2, String param3) {
        if (this.visible) {
            this.attribute.checkAnnotationProperty(param1, this.annotationName, param3);
            this.visitField(param1, param3);
        }
        if (this.delegate != null) {
            this.delegate.visitEnum(param1, param2, param3);
        }
    }

    private final void visitField(String param1, Object param2) {
        this.classModel.setProperty(this.annotationName.getSimpleName() + "." + param1, param2 == null ? null : param2.toString());
    }
}
