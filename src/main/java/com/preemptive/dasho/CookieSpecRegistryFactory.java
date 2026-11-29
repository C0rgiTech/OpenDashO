package com.preemptive.dasho;

import com.preemptive.dasho.CookieSpecProvider;
import com.preemptive.dasho.DefaultCookieSpecProvider;
import com.preemptive.dasho.DomainSuffixMatcher;
import com.preemptive.dasho.IgnoreCookiesSpecProvider;
import com.preemptive.dasho.ItemRegistryBuilder;
import com.preemptive.dasho.NamedOptionResolver;
import com.preemptive.dasho.StandardCookieSpecProvider;
import com.preemptive.dasho.StringFunction;

public final class CookieSpecRegistryFactory {
    public static ItemRegistryBuilder<CookieSpecProvider> createRegistry(DomainSuffixMatcher param0) {
        DefaultCookieSpecProvider v1 = new DefaultCookieSpecProvider(param0);
        StandardCookieSpecProvider v2 = new StandardCookieSpecProvider(StandardCookieSpecProvider.CookiePolicy.RELAXED, param0);
        StandardCookieSpecProvider v3 = new StandardCookieSpecProvider(StandardCookieSpecProvider.CookiePolicy.STRICT, param0);
        return ItemRegistryBuilder.<CookieSpecProvider>create().put("default", v1).put("best-match", v1).put("compatibility", v1).put("standard", (DefaultCookieSpecProvider)((Object)v2)).put("standard-strict", (DefaultCookieSpecProvider)((Object)v3)).put("netscape", (DefaultCookieSpecProvider)((Object)new NamedOptionResolver())).put("ignoreCookies", (DefaultCookieSpecProvider)((Object)new IgnoreCookiesSpecProvider()));
    }

    public static StringFunction<CookieSpecProvider> createLookup(DomainSuffixMatcher param0) {
        return CookieSpecRegistryFactory.createRegistry(param0).build();
    }
}

