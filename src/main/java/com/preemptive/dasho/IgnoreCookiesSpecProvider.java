package com.preemptive.dasho;

import com.preemptive.dasho.CookieSpec2;
import com.preemptive.dasho.CookieSpecProvider;
import com.preemptive.dasho.EmptyAnnotationInfo;
import com.preemptive.dasho.HttpContext;

public class IgnoreCookiesSpecProvider
implements CookieSpecProvider {
    private volatile CookieSpec2 cookieSpec;

    @Override
    public CookieSpec2 createCookieSpec(HttpContext param1) {
        if (this.cookieSpec != null) return this.cookieSpec;
        IgnoreCookiesSpecProvider v2 = this;
        synchronized (v2) {
            if (this.cookieSpec != null) return this.cookieSpec;
            this.cookieSpec = new EmptyAnnotationInfo();
            return this.cookieSpec;
        }
    }
}

