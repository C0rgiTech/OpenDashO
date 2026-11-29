package com.preemptive.dasho;

@FunctionalInterface
public interface PropertySetter<TPropertyDefiner, TValueType> {
    public void setProperty(TPropertyDefiner var1, TValueType var2);
}

