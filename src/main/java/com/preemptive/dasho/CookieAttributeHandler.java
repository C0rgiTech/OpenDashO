package com.preemptive.dasho;

import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.SetCookie;

public interface CookieAttributeHandler {
    public void parse(SetCookie var1, String var2) throws MalformedCookieException;

    public void validate(HttpCookie var1, HttpEndpoint2 var2) throws MalformedCookieException;

    public boolean match(HttpCookie var1, HttpEndpoint2 var2);
}

