package com.preemptive.dasho;

import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.SetCookie;
import com.preemptive.dasho.SettableCookie;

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

