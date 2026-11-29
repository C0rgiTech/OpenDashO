package com.preemptive.dasho.project.rules;

@FunctionalInterface
public interface PropertySetter<TPropertyDefiner, TValueType> {
    public void setProperty(TPropertyDefiner var1, TValueType var2);
}
