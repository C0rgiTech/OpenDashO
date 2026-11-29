package com.preemptive.dasho.support.logging;

public class UnexpectedStateException
extends IllegalStateException {
    private static final long serialVersionUID = -8243587425648536702L;

    public UnexpectedStateException(String param1, Throwable param2) {
        super(param1, param2);
    }
}
