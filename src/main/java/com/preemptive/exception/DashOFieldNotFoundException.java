package com.preemptive.exception;

import com.preemptive.exception.DashOException;

public class DashOFieldNotFoundException
extends DashOException {
    public DashOFieldNotFoundException(String param1) {
        super(param1);
    }

    public DashOFieldNotFoundException(Throwable param1) {
        super(param1.getMessage(), param1);
    }
}

