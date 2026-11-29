package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.MalformedCookieException;

public interface CookieAttributeHandler {
    public void parse(SetCookie var1, String var2) throws MalformedCookieException;

    public void validate(HttpCookie var1, HttpEndpoint2 var2) throws MalformedCookieException;

    public boolean match(HttpCookie var1, HttpEndpoint2 var2);
}
