package com.preemptive.dasho.project.model;

import com.preemptive.dasho.engine.rename.NameMatchRule;
import com.preemptive.dasho.dox.model.FieldType;

public abstract class FieldTypeProperty<T extends FieldType>
extends NameMatchRule<T> {
    public FieldTypeProperty(T param1) {
        super(param1);
    }

    public final T getFieldType() {
        return (T)((FieldType)this.javaType);
    }

    public void setName(String param1) {
        ((FieldType)this.javaType).setName(param1);
        this.invalidateIgnoredCache();
    }

    public void setModifiers(String param1) {
        ((FieldType)this.javaType).setModifiers(param1);
    }

    public void setAnnotations(String param1) {
        ((FieldType)this.javaType).setAnnotations(param1);
    }
}
