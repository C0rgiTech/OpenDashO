package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.DomainSuffixMatcher;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.SetCookie;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CookieDomainPolicy
implements CookieAttributeHandler3 {
    private final CookieAttributeHandler3 delegateHandler;
    private final DomainSuffixMatcher cookieStoreHolder;
    private final Map<String, Boolean> domainFlags;

    private static Map<String, Boolean> getDomainFlags() {
        ConcurrentHashMap<String, Boolean> v0 = new ConcurrentHashMap<String, Boolean>();
        v0.put(".localhost.", Boolean.TRUE);
        v0.put(".test.", Boolean.TRUE);
        v0.put(".local.", Boolean.TRUE);
        v0.put(".local", Boolean.TRUE);
        v0.put(".localdomain", Boolean.TRUE);
        return v0;
    }

    public CookieDomainPolicy(CookieAttributeHandler3 param1, DomainSuffixMatcher param2) {
        this.delegateHandler = ArgumentAssertions.checkNotNull(param1, "Cookie handler");
        this.cookieStoreHolder = ArgumentAssertions.checkNotNull(param2, "Public suffix matcher");
        this.domainFlags = CookieDomainPolicy.getDomainFlags();
    }

    @Override
    public boolean match(HttpCookie param1, HttpEndpoint2 param2) {
        String v5;
        String v3 = param1.getDescription();
        if (v3 == null) {
            return false;
        }
        int v4 = v3.indexOf(46);
        if (v4 >= 0 ? !this.domainFlags.containsKey(v5 = v3.substring(v4)) && this.cookieStoreHolder.isKnownSuffix(v3) : !v3.equalsIgnoreCase(param2.getHost()) && this.cookieStoreHolder.isKnownSuffix(v3)) {
            return false;
        }
        return this.delegateHandler.match(param1, param2);
    }

    @Override
    public void parse(SetCookie param1, String param2) throws MalformedCookieException {
        this.delegateHandler.parse(param1, param2);
    }

    @Override
    public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
        this.delegateHandler.validate(param1, param2);
    }

    @Override
    public String getAttributeName() {
        return this.delegateHandler.getAttributeName();
    }

    public static CookieAttributeHandler3 createHandler(CookieAttributeHandler3 param0, DomainSuffixMatcher param1) {
        CookieAttributeHandler3 cookieAttributeHandler3;
        ArgumentAssertions.checkNotNull(param0, "Cookie attribute handler");
        if (param1 != null) {
            cookieAttributeHandler3 = new CookieDomainPolicy(param0, param1);
            return cookieAttributeHandler3;
        }
        cookieAttributeHandler3 = param0;
        return cookieAttributeHandler3;
    }
}

