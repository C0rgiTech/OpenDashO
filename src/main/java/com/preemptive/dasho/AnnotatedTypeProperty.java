package com.preemptive.dasho;

import com.preemptive.dasho.AbstractTypeAdapter;
import com.preemptive.dasho.AnnotatedTypeMatchRule;
import com.preemptive.dasho.AnnotationExpression;
import com.preemptive.dasho.dox.model.AnnotatedJavaType;
import com.preemptive.dasho.dox.model.ObjectFactory;

public abstract class AnnotatedTypeProperty<T extends AnnotatedJavaType>
extends AbstractTypeAdapter<T> {
    private final AnnotationExpression typeMirror;

    public AnnotatedTypeProperty(T param1, ObjectFactory param2) {
        super(param1, param2);
        this.typeMirror = new AnnotatedTypeMatchRule((AnnotatedJavaType)param1);
    }

    @Override
    public AnnotationExpression getJavaType() {
        return this.typeMirror;
    }
}

