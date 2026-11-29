package com.preemptive.exception;

public class DashOException
extends Exception {
    public DashOException(String param1) {
        super(param1);
    }

    public DashOException(String param1, Throwable param2) {
        super(param1, param2);
    }

    public DashOException(Throwable param1) {
        super(param1);
    }
}

