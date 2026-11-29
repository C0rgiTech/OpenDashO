package com.preemptive.dasho.support.logging;

import java.io.InterruptedIOException;

public class ConnectTimeoutException2
extends InterruptedIOException {
    private static final long serialVersionUID = 4973849966012490112L;

    public ConnectTimeoutException2(String param1) {
        super(param1);
    }

    public ConnectTimeoutException2(String param1, Throwable param2) {
        super(param1);
        if (param2 != null) {
            this.initCause(param2);
        }
    }
}
