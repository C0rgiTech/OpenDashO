package com.preemptive.dasho;

import com.preemptive.dasho.AnnotationClassesRule;
import com.preemptive.dasho.AnnotationEntry;
import com.preemptive.dasho.AnnotationExpression;
import com.preemptive.dasho.AnnotationModel;
import com.preemptive.dasho.JavaTypeProperty;
import com.preemptive.dasho.ProjectItemProvider;
import com.preemptive.dasho.dox.model.AnnotationClassesType;
import com.preemptive.dasho.dox.model.ObjectFactory;
import java.util.ArrayList;
import java.util.List;

public final class AnnotationClassMethodEditor
extends JavaTypeProperty<AnnotationClassesType.Method>
implements ProjectItemProvider {
    private final List<AnnotationEntry> annotations = new ArrayList<AnnotationEntry>();
    private final ObjectFactory objectFactory;

    public AnnotationClassMethodEditor(AnnotationClassesType.Method param1, ObjectFactory param2) {
        super(param1);
        this.objectFactory = param2;
        AnnotationClassesRule.toAnnotationModels(param1.getAnnotation(), this.annotations);
    }

    @Override
    public List<? extends AnnotationModel> getAnnotations() {
        return this.annotations;
    }

    public final void removeSelected() {
        List v1 = ((AnnotationClassesType.Method)this.javaType).getAnnotation();
        v1.clear();
        for (AnnotationEntry v3 : this.annotations) {
            v3.toXml(this.objectFactory);
            v1.add(v3.annotationType);
        }
    }

    @Override
    public void setSignature(String param1) {
        ((AnnotationClassesType.Method)this.javaType).setSignature(param1);
        this.reset();
    }

    @Override
    public String getSignature() {
        return ((AnnotationClassesType.Method)this.javaType).getSignature();
    }

    @Override
    public AnnotationExpression getJavaType() {
        return null;
    }
}

