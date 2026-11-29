package com.preemptive.dasho;

@FunctionalInterface
public interface PropertyGetter<TPropertyDefiner, TValueType> {
    public TValueType getProperty(TPropertyDefiner var1);
}

