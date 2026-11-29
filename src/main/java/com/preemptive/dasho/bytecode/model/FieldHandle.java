package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.support.validation.Preconditions6;
import java.lang.reflect.Field;

public final class FieldHandle {
    private final Field field;

    public FieldHandle(Field param1) {
        Preconditions6.checkNotNull(param1);
        this.field = param1;
    }
}
