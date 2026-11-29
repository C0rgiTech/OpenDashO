package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.MalformedCookieException;

public class CommentUrlAttributeHandler
implements CookieAttributeHandler3 {
    @Override
    public void parse(SetCookie param1, String param2) throws MalformedCookieException {
        if (param1 instanceof SettableCookie) {
            SettableCookie v3 = (SettableCookie)param1;
            v3.setCookieName(param2);
        }
    }

    @Override
    public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
    }

    @Override
    public boolean match(HttpCookie param1, HttpEndpoint2 param2) {
        return true;
    }

    @Override
    public String getAttributeName() {
        return "commenturl";
    }
}
