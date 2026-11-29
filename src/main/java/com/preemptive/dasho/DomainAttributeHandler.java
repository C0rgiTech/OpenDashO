package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.CookieRestrictionViolationException;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.SetCookie;
import java.util.Locale;

public class DomainAttributeHandler
implements CookieAttributeHandler3 {
    @Override
    public void parse(SetCookie param1, String param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        if (param2 == null) {
            throw new MalformedCookieException("Missing value for domain attribute");
        }
        if (!param2.trim().isEmpty()) {
            param1.setDomain(param2);
            return;
        }
        throw new MalformedCookieException("Blank value for domain attribute");
    }

    @Override
    public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        String v3 = param2.getHost();
        String v4 = param1.getDescription();
        if (v4 == null) {
            throw new CookieRestrictionViolationException("Cookie domain may not be null");
        }
        if (v4.equals(v3)) return;
        int v5 = v4.indexOf(46);
        if (v5 == -1) {
            throw new CookieRestrictionViolationException("Domain attribute \"" + v4 + "\" does not match the host \"" + v3 + "\"");
        }
        if (!v4.startsWith(".")) {
            throw new CookieRestrictionViolationException("Domain attribute \"" + v4 + "\" violates RFC 2109: domain must start with a dot");
        }
        v5 = v4.indexOf(46, 1);
        if (v5 < 0) throw new CookieRestrictionViolationException("Domain attribute \"" + v4 + "\" violates RFC 2109: domain must contain an embedded dot");
        if (v5 == v4.length() - 1) {
            throw new CookieRestrictionViolationException("Domain attribute \"" + v4 + "\" violates RFC 2109: domain must contain an embedded dot");
        }
        if (!(v3 = v3.toLowerCase(Locale.ROOT)).endsWith(v4)) {
            throw new CookieRestrictionViolationException("Illegal domain attribute \"" + v4 + "\". Domain of origin: \"" + v3 + "\"");
        }
        String v6 = v3.substring(0, v3.length() - v4.length());
        if (v6.indexOf(46) == -1) return;
        throw new CookieRestrictionViolationException("Domain attribute \"" + v4 + "\" violates RFC 2109: host minus domain may not contain any dots");
    }

    @Override
    public boolean match(HttpCookie param1, HttpEndpoint2 param2) {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        String v3 = param2.getHost();
        String v4 = param1.getDescription();
        if (v4 == null) {
            return false;
        }
        if (v3.equals(v4)) return true;
        if (!v4.startsWith(".")) return false;
        if (!v3.endsWith(v4)) return false;
        return true;
    }

    @Override
    public String getAttributeName() {
        return "domain";
    }
}

