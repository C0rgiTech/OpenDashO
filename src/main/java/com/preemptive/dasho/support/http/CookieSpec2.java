package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.MalformedCookieException;
import java.util.List;

public interface CookieSpec2 {
    public int getVersion();

    public List<HttpCookie> parse(AttributeValue var1, HttpEndpoint2 var2) throws MalformedCookieException;

    public void validate(HttpCookie var1, HttpEndpoint2 var2) throws MalformedCookieException;

    public boolean matchCookie(HttpCookie var1, HttpEndpoint2 var2);

    public List<AttributeValue> formatCookies(List<HttpCookie> var1);

    public AttributeValue getVersionHeader();
}
