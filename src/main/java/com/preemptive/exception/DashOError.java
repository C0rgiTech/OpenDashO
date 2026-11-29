package com.preemptive.exception;

public class DashOError
extends RuntimeException {
    public DashOError(String param1) {
        super(param1);
    }

    public DashOError(String param1, Throwable param2) {
        super(param1, param2);
    }
}

