package com.preemptive.dasho;

import com.preemptive.dasho.AnnotationExpression;
import com.preemptive.dasho.BuildContext;
import com.preemptive.dasho.JavaTypeProperty;
import com.preemptive.dasho.TaskStatus;
import com.preemptive.dasho.dox.model.CheckLocationMethodType;

public final class CheckLocationMethodModel
extends JavaTypeProperty<CheckLocationMethodType>
implements TaskStatus {
    private BuildContext memberReference;
    private boolean configured;

    public CheckLocationMethodModel(CheckLocationMethodType param1) {
        super(param1);
    }

    @Override
    public AnnotationExpression getJavaType() {
        return null;
    }

    @Override
    public String getSignature() {
        return ((CheckLocationMethodType)this.javaType).getSignature();
    }

    @Override
    public void setSignature(String param1) {
        ((CheckLocationMethodType)this.javaType).setSignature(param1);
        this.reset();
    }

    public BuildContext getMemberReference() {
        return this.memberReference;
    }

    public void setMemberReference(BuildContext param1) {
        this.memberReference = param1;
    }

    @Override
    public void markConfigured() {
        this.configured = true;
    }

    @Override
    public void clearConfigured() {
        this.configured = false;
    }

    @Override
    public boolean isConfigured() {
        return this.configured;
    }

    @Override
    public boolean isCancelled() {
        return true;
    }
}

