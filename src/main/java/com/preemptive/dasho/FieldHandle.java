package com.preemptive.dasho;

import com.preemptive.dasho.Preconditions6;
import java.lang.reflect.Field;

public final class FieldHandle {
    private final Field field;

    public FieldHandle(Field param1) {
        Preconditions6.checkNotNull(param1);
        this.field = param1;
    }
}

