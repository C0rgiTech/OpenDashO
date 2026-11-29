package com.preemptive.dasho.bytecode.model;

import com.preemptive.dasho.support.logging.ParseException;

public class AbstractElement
extends ParseException {
    private static final long serialVersionUID = -2143571074341228994L;

    public AbstractElement() {
    }

    public AbstractElement(String param1) {
        super(param1);
    }

    public AbstractElement(String param1, Throwable param2) {
        super(param1, param2);
    }
}
