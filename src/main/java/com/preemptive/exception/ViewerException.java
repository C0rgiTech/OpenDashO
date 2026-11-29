package com.preemptive.exception;

import com.preemptive.exception.DashOException;

public class ViewerException
extends DashOException {
    public ViewerException(String param1) {
        super(param1);
    }

    public ViewerException(String param1, Throwable param2) {
        super(param1, param2);
    }
}

