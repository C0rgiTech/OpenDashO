package com.preemptive.dasho;

import com.preemptive.dasho.GenericTypeResolver;
import java.lang.reflect.Field;

public class ReflectiveFieldInfo
extends GenericTypeResolver {
    private final Field field;

    public ReflectiveFieldInfo(Field param1) {
        super(param1.getName(), param1.getType(), param1.getGenericType());
        this.field = param1;
        param1.setAccessible(true);
    }

    @Override
    public void setValue(Object param1, Object param2) throws Exception {
        this.field.set(param1, param2);
    }
}

