package com.preemptive.dasho.project.model;

import com.preemptive.dasho.support.concurrent.Condition;
import com.preemptive.dasho.support.collections.ValueProvider2;
import com.preemptive.dasho.dox.model.JavaType;
import com.preemptive.dasho.dox.model.ObjectFactory;
import java.util.List;

public abstract class AbstractTypeAdapter<T extends JavaType>
extends ClassModel<T>
implements Condition,
ValueProvider2<T> {
    private boolean modified;

    public AbstractTypeAdapter(T param1, ObjectFactory param2) {
        super(param1);
        this.applyJavaType(param1, param2);
    }

    public abstract void applyJavaType(T var1, ObjectFactory var2);

    @Override
    public abstract JavaTypeProperty<? extends JavaType> createMethod(String var1, String var2, String var3, String var4);

    @Override
    public abstract FieldTypeProperty<? extends JavaType> createField(String var1, String var2, String var3);

    @Override
    public abstract List<? extends PatternMatcher<? extends JavaType>> getEntries();

    @Override
    public abstract boolean isInterface();

    public abstract void reset();

    @Override
    public boolean isClassExcluded() {
        return this.modified;
    }

    public void setEnabled(boolean param1) {
        this.modified = param1;
    }

    @Override
    public T getType() {
        this.reset();
        return (T)this.javaType;
    }
}
