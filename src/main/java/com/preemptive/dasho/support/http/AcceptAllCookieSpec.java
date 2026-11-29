package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.MalformedCookieException;

public abstract class AcceptAllCookieSpec
implements CookieAttributeHandler {
    @Override
    public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
    }

    @Override
    public boolean match(HttpCookie param1, HttpEndpoint2 param2) {
        return true;
    }
}
