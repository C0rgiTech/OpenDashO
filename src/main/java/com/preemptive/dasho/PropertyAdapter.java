package com.preemptive.dasho;

import com.preemptive.dasho.PropertyGetter;
import com.preemptive.dasho.PropertySetter;

public interface PropertyAdapter<TPropertyDefiner, TValueType>
extends PropertyGetter<TPropertyDefiner, TValueType>,
PropertySetter<TPropertyDefiner, TValueType> {
}

