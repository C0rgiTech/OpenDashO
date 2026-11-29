package com.preemptive.dasho;

import com.preemptive.dasho.AnnotatedTypeMatchRule;
import com.preemptive.dasho.AnnotationExpression;
import com.preemptive.dasho.EnabledState;
import com.preemptive.dasho.FieldTypeProperty;
import com.preemptive.dasho.dox.model.AnnotatedJavaType;
import com.preemptive.dasho.dox.model.EntryFieldType;

public final class FieldTypeSelector
extends FieldTypeProperty<EntryFieldType>
implements EnabledState {
    private AnnotationExpression fieldType;

    public FieldTypeSelector(EntryFieldType param1) {
        super(param1);
        this.fieldType = new AnnotatedTypeMatchRule((AnnotatedJavaType)param1);
    }

    @Override
    public AnnotationExpression getJavaType() {
        return this.fieldType;
    }

    @Override
    public void setIncludeInherited(boolean param1) {
        boolean v2 = ((EntryFieldType)this.javaType).isRename();
        if (v2 != param1) {
            ((EntryFieldType)this.javaType).setRename(Boolean.valueOf(param1));
        }
    }

    @Override
    public boolean isIncludeInherited() {
        return ((EntryFieldType)this.javaType).isRename();
    }
}

