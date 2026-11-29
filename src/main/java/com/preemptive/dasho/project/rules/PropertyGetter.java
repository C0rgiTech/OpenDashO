package com.preemptive.dasho.project.rules;

@FunctionalInterface
public interface PropertyGetter<TPropertyDefiner, TValueType> {
    public TValueType getProperty(TPropertyDefiner var1);
}
