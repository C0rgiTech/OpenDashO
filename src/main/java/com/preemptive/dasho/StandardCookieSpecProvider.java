package com.preemptive.dasho;

import com.preemptive.dasho.CookieAttributeHandler2;
import com.preemptive.dasho.CookieDomainPolicy;
import com.preemptive.dasho.CookieExpiresHandler;
import com.preemptive.dasho.CookieSpec2;
import com.preemptive.dasho.CookieSpecProvider;
import com.preemptive.dasho.DomainSuffixMatcher;
import com.preemptive.dasho.EndpointRuleMatcher;
import com.preemptive.dasho.ExpiresAttributeHandler;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.LaxCookieSpec;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.MaxAgeAttributeHandler;
import com.preemptive.dasho.MaxAgeCookieAttributeHandler;
import com.preemptive.dasho.PathAttributeHandler;
import com.preemptive.dasho.Rfc6265StrictCookieSpec;

public class StandardCookieSpecProvider
implements CookieSpecProvider {
    private final CookiePolicy policy;
    private final DomainSuffixMatcher publicSuffixMatcher;
    private volatile CookieSpec2 cookieSpec;

    public StandardCookieSpecProvider(CookiePolicy param1, DomainSuffixMatcher param2) {
        this.policy = param1 != null ? param1 : CookiePolicy.RELAXED;
        this.publicSuffixMatcher = param2;
    }

    public StandardCookieSpecProvider() {
        this(CookiePolicy.RELAXED, null);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public CookieSpec2 createCookieSpec(HttpContext param1) {
        if (this.cookieSpec != null) return this.cookieSpec;
        StandardCookieSpecProvider v2 = this;
        synchronized (v2) {
            if (this.cookieSpec != null) return this.cookieSpec;
            switch (this.policy) {
                case STRICT: {
                    this.cookieSpec = new Rfc6265StrictCookieSpec(new PathAttributeHandler(), CookieDomainPolicy.createHandler(new CookieAttributeHandler2(), this.publicSuffixMatcher), new MaxAgeCookieAttributeHandler(), new EndpointRuleMatcher(), new CookieExpiresHandler(Rfc6265StrictCookieSpec.DATE_FORMATS));
                    break;
                }
                case IE_MEDIUM_SECURITY: {
                    this.cookieSpec = new LaxCookieSpec(new PathAttributeHandler(){

                        @Override
                        public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
                        }
                    }, CookieDomainPolicy.createHandler(new CookieAttributeHandler2(), this.publicSuffixMatcher), new MaxAgeCookieAttributeHandler(), new EndpointRuleMatcher(), new CookieExpiresHandler(Rfc6265StrictCookieSpec.DATE_FORMATS));
                    break;
                }
                default: {
                    this.cookieSpec = new LaxCookieSpec(new PathAttributeHandler(), CookieDomainPolicy.createHandler(new CookieAttributeHandler2(), this.publicSuffixMatcher), new MaxAgeAttributeHandler(), new EndpointRuleMatcher(), new ExpiresAttributeHandler());
                    break;
                }
            }
            return this.cookieSpec;
        }
    }

    public static enum CookiePolicy {
        STRICT,
        RELAXED,
        IE_MEDIUM_SECURITY;

    }
}

