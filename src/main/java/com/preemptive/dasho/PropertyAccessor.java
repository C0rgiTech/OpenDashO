package com.preemptive.dasho;

import com.preemptive.dasho.PropertyAdapter;
import com.preemptive.dasho.PropertyGetter;
import com.preemptive.dasho.PropertySetter;

public class PropertyAccessor<TPropertyDefiner, TValueType>
implements PropertyAdapter<TPropertyDefiner, TValueType> {
    private final PropertySetter<TPropertyDefiner, TValueType> setter;
    private final PropertyGetter<TPropertyDefiner, TValueType> getter;

    private PropertyAccessor(PropertyGetter<TPropertyDefiner, TValueType> param1, PropertySetter<TPropertyDefiner, TValueType> param2) {
        this.setter = param2;
        this.getter = param1;
    }

    @Override
    public TValueType getProperty(TPropertyDefiner param1) {
        return this.getter.getProperty(param1);
    }

    @Override
    public void setProperty(TPropertyDefiner param1, TValueType param2) {
        this.setter.setProperty(param1, param2);
    }

    public static <T, U> PropertyAdapter<T, U> createa47(PropertyGetter<T, U> param0, PropertySetter<T, U> param1) {
        return new PropertyAccessor<T, U>(param0, param1);
    }
}

