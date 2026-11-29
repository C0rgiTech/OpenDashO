package com.preemptive.dasho.project.model;

import com.preemptive.dasho.bytecode.model.AnnotationExpression;
import com.preemptive.dasho.project.rules.ClassRuleFormatter;
import com.preemptive.dasho.support.collections.IntFlagPredicate;
import com.preemptive.dasho.annotations.NonNull;
import com.preemptive.dasho.support.collections.PredicateRegistry;
import com.preemptive.dasho.dox.model.JavaType;

public abstract class AbstractJavaMember<T extends JavaType> {
    private Boolean ignoredCache;
    public final T javaType;

    public AbstractJavaMember(T param1) {
        this.javaType = param1;
    }

    public String getName() {
        return this.javaType.getName();
    }

    public String getModifierText() {
        return this.javaType.getModifiers();
    }

    public final IntFlagPredicate getModifiers() {
        return PredicateRegistry.lookup(this.getModifierText());
    }

    public String toString() {
        String v1 = this.getName();
        return v1 == null ? "" : v1;
    }

    public boolean hasPattern() {
        if (this.ignoredCache == null) {
            this.ignoredCache = ClassRuleFormatter.isPattern(this.getName()) ? Boolean.TRUE : Boolean.FALSE;
        }
        return this.ignoredCache;
    }

    public void invalidateIgnoredCache() {
        this.ignoredCache = null;
    }

    public abstract AnnotationExpression getJavaType();

    @NonNull
    public String getCurrentName() {
        AnnotationExpression v1 = this.getJavaType();
        if (v1 == null) {
            return "";
        }
        return v1.getExpression();
    }
}
