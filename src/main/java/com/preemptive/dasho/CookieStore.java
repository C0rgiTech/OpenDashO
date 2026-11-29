package com.preemptive.dasho;

import com.preemptive.dasho.HttpCookie;
import java.util.Date;
import java.util.List;

public interface CookieStore {
    public void addCookie(HttpCookie var1);

    public List<HttpCookie> getCookies();

    public boolean clearExpired(Date var1);
}

