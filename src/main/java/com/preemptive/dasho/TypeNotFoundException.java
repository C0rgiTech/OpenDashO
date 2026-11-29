package com.preemptive.dasho;

import com.preemptive.dasho.ClassName;
import com.preemptive.dasho.UnsupportedFormatException;

public class TypeNotFoundException
extends UnsupportedFormatException {
    public TypeNotFoundException(String param1) {
        this(null, param1);
    }

    public TypeNotFoundException(String param1, String param2) {
        this(param1, new ClassName(param2.replace('\\', '.')));
    }

    public TypeNotFoundException(String param1, ClassName param2) {
        this(param1, param2, null);
    }

    public TypeNotFoundException(String param1, ClassName param2, String param3) {
        super((param1 == null ? "" : param1 + " ") + param2.getDottedName() + " not found" + (param3 == null ? "" : "; used by " + param3));
    }
}

