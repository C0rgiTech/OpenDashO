package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedTypeMatchRule;
import com.preemptive.dasho.AnnotationExpression;
import com.preemptive.dasho.EnabledState;
import com.preemptive.dasho.JavaTypeProperty;
import com.preemptive.dasho.dox.model.AnnotatedJavaType;
import com.preemptive.dasho.dox.model.EntryMethodType;

public final class EntryMethodWrapper
extends JavaTypeProperty<EntryMethodType>
implements EnabledState {
    private AnnotationExpression javaTypeLocal;

    public EntryMethodWrapper(EntryMethodType param1) {
        super(param1);
        this.javaTypeLocal = new AnnotatedTypeMatchRule((AnnotatedJavaType)param1);
    }

    @Override
    public AnnotationExpression getJavaType() {
        return this.javaTypeLocal;
    }

    @Override
    public String getSignature() {
        return ((EntryMethodType)this.javaType).getSignature();
    }

    @Override
    public void setSignature(String param1) {
        ((EntryMethodType)this.javaType).setSignature(param1);
        this.reset();
    }

    @Override
    public void setIncludeInherited(boolean param1) {
        boolean v2 = ((EntryMethodType)this.javaType).isRename();
        if (v2 != param1) {
            ((EntryMethodType)this.javaType).setRename(Boolean.valueOf(param1));
        }
    }

    @Override
    public boolean isIncludeInherited() {
        return ((EntryMethodType)this.javaType).isRename();
    }
}

