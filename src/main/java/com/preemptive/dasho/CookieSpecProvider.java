package com.preemptive.dasho;

import com.preemptive.dasho.CookieSpec2;
import com.preemptive.dasho.HttpContext;

public interface CookieSpecProvider {
    public CookieSpec2 createCookieSpec(HttpContext var1);
}

