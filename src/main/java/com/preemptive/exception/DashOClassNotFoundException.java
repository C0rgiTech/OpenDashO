package com.preemptive.exception;

import com.preemptive.dasho.ClassName;
import com.preemptive.exception.DashOException;

public class DashOClassNotFoundException
extends DashOException {
    private final ClassName classReference;

    public DashOClassNotFoundException(ClassName param1) {
        this("Class not found: " + param1.getName(), param1.getName());
    }

    public DashOClassNotFoundException(String param1, ClassName param2) {
        super(param1);
        this.classReference = param2;
    }

    public DashOClassNotFoundException(String param1, String param2) {
        this(param1, new ClassName(param2));
    }

    public DashOClassNotFoundException(DashOClassNotFoundException param1, String param2) {
        super(param1.getMessage() + param2, param1);
        this.classReference = param1.getClassReference();
    }

    public ClassName getClassReference() {
        return this.classReference;
    }
}

