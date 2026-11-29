package com.preemptive.dasho.support.http;

import java.util.Date;
import java.util.List;

public interface CookieStore {
    public void addCookie(HttpCookie var1);

    public List<HttpCookie> getCookies();

    public boolean clearExpired(Date var1);
}
