package com.preemptive.dasho.project.rules;


public interface PropertyAdapter<TPropertyDefiner, TValueType>
extends PropertyGetter<TPropertyDefiner, TValueType>,
PropertySetter<TPropertyDefiner, TValueType> {
}
