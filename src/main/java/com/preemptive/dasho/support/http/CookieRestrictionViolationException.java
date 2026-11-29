package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.MalformedCookieException;

public class CookieRestrictionViolationException
extends MalformedCookieException {
    private static final long serialVersionUID = 7371235577078589013L;

    public CookieRestrictionViolationException() {
    }

    public CookieRestrictionViolationException(String param1) {
        super(param1);
    }
}
