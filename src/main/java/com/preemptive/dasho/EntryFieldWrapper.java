package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedTypeMatchRule;
import com.preemptive.dasho.AnnotationExpression;
import com.preemptive.dasho.JavaTypeProperty;
import com.preemptive.dasho.dox.model.AnnotatedJavaType;
import com.preemptive.dasho.dox.model.MethodType;

public class EntryFieldWrapper
extends JavaTypeProperty<MethodType> {
    private final AnnotationExpression javaType;

    public EntryFieldWrapper(MethodType param1) {
        super(param1);
        this.javaType = new AnnotatedTypeMatchRule((AnnotatedJavaType)param1);
    }

    @Override
    public AnnotationExpression getJavaType() {
        return this.javaType;
    }

    @Override
    public String getSignature() {
        return ((MethodType)this.javaType).getSignature();
    }

    @Override
    public void setSignature(String param1) {
        ((MethodType)this.javaType).setSignature(param1);
        this.reset();
    }

    public void setSignature2(String param1) {
        this.javaType.setPatternText(param1);
    }

    @Override
    public String getCurrentName() {
        return this.javaType.getExpression();
    }
}

