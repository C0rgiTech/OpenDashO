package com.preemptive.dasho;

import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import java.util.List;

public interface CookieSpec2 {
    public int getVersion();

    public List<HttpCookie> parse(AttributeValue var1, HttpEndpoint2 var2) throws MalformedCookieException;

    public void validate(HttpCookie var1, HttpEndpoint2 var2) throws MalformedCookieException;

    public boolean matchCookie(HttpCookie var1, HttpEndpoint2 var2);

    public List<AttributeValue> formatCookies(List<HttpCookie> var1);

    public AttributeValue getVersionHeader();
}

