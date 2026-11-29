package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedTypeMatchRule;
import com.preemptive.dasho.AnnotationExpression;
import com.preemptive.dasho.FieldTypeProperty;
import com.preemptive.dasho.dox.model.AnnotatedJavaType;
import com.preemptive.dasho.dox.model.FieldType;

public class FieldMemberEditor
extends FieldTypeProperty<FieldType> {
    private AnnotationExpression fieldType;

    public FieldMemberEditor(FieldType param1) {
        super(param1);
        this.fieldType = new AnnotatedTypeMatchRule((AnnotatedJavaType)param1);
    }

    @Override
    public AnnotationExpression getJavaType() {
        return this.fieldType;
    }
}

