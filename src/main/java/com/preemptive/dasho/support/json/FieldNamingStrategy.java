package com.preemptive.dasho.support.json;

import java.lang.reflect.Field;

public interface FieldNamingStrategy {
    public String transform(Field var1);
}
