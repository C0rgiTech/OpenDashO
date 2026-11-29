package com.preemptive.dasho;

import java.security.GeneralSecurityException;

public class ServletAuthenticationException
extends GeneralSecurityException {
    public ServletAuthenticationException() {
    }

    public ServletAuthenticationException(String param1) {
        super(param1);
    }

    public ServletAuthenticationException(Throwable param1) {
        super(param1);
    }
}

