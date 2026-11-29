package com.preemptive.dasho;

import com.preemptive.dasho.CookieAttributeHandler;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;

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

