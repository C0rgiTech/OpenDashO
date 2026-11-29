package com.preemptive.dasho.support.http;

import java.io.IOException;

public class HttpTransportException
extends IOException {
    private static final long serialVersionUID = -5596590843227115865L;

    public HttpTransportException() {
    }

    public HttpTransportException(String param1) {
        super(param1);
    }

    public HttpTransportException(Throwable param1) {
        this.initCause(param1);
    }
}
