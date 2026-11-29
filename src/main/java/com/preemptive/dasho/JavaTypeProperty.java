package com.preemptive.dasho;

import com.preemptive.dasho.AbstractRenameRule;
import com.preemptive.dasho.dox.model.JavaType;

public abstract class JavaTypeProperty<T extends JavaType>
extends AbstractRenameRule<T> {
    public JavaTypeProperty(T param1) {
        super(param1);
    }

    public final T getTargetJavaType() {
        return (T)this.javaType;
    }

    public void setName(String param1) {
        this.javaType.setName(param1);
        this.invalidateIgnoredCache();
    }

    public abstract void setSignature(String var1);

    public final void setModifiers(String param1) {
        this.javaType.setModifiers(param1);
    }
}

