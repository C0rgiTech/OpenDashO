package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.ConnectTimeoutException;

public class ClientProtocolException
extends ConnectTimeoutException {
    private static final long serialVersionUID = -7898874842020245128L;

    public ClientProtocolException() {
    }

    public ClientProtocolException(String param1) {
        super(param1);
    }
}
