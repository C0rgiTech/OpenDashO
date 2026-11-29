package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ClientCookie;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.CookieRestrictionViolationException;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.SetCookie;
import java.util.Locale;

public class CookieSpecVersionHandler
implements CookieAttributeHandler3 {
    @Override
    public void parse(SetCookie param1, String param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        if (param2 == null) {
            throw new MalformedCookieException("Missing value for domain attribute");
        }
        if (param2.trim().isEmpty()) {
            throw new MalformedCookieException("Blank value for domain attribute");
        }
        String v3 = param2.toLowerCase(Locale.ROOT);
        if (!param2.startsWith(".")) {
            v3 = '.' + v3;
        }
        param1.setDomain(v3);
    }

    public boolean matchDomain(String param1, String param2) {
        if (param1.equals(param2)) return true;
        if (!param2.startsWith(".")) return false;
        if (!param1.endsWith(param2)) return false;
        return true;
    }

    @Override
    public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        String v3 = param2.getHost().toLowerCase(Locale.ROOT);
        if (param1.getDescription() == null) {
            throw new CookieRestrictionViolationException("Invalid cookie state: domain not specified");
        }
        String v4 = param1.getDescription().toLowerCase(Locale.ROOT);
        if (param1 instanceof ClientCookie && ((ClientCookie)param1).containsAttribute("domain")) {
            if (!v4.startsWith(".")) {
                throw new CookieRestrictionViolationException("Domain attribute \"" + param1.getDescription() + "\" violates RFC 2109: domain must start with a dot");
            }
            int v5 = v4.indexOf(46, 1);
            if (!(v5 >= 0 && v5 != v4.length() - 1 || v4.equals(".local"))) {
                throw new CookieRestrictionViolationException("Domain attribute \"" + param1.getDescription() + "\" violates RFC 2965: the value contains no embedded dots " + "and the value is not .local");
            }
            if (!this.matchDomain(v3, v4)) {
                throw new CookieRestrictionViolationException("Domain attribute \"" + param1.getDescription() + "\" violates RFC 2965: effective host name does not " + "domain-match domain attribute.");
            }
            String v6 = v3.substring(0, v3.length() - v4.length());
            if (v6.indexOf(46) == -1) return;
            throw new CookieRestrictionViolationException("Domain attribute \"" + param1.getDescription() + "\" violates RFC 2965: " + "effective host minus domain may not contain any dots");
        } else {
            if (param1.getDescription().equals(v3)) return;
            throw new CookieRestrictionViolationException("Illegal domain attribute: \"" + param1.getDescription() + "\"." + "Domain of origin: \"" + v3 + "\"");
        }
    }

    @Override
    public boolean match(HttpCookie param1, HttpEndpoint2 param2) {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        String v3 = param2.getHost().toLowerCase(Locale.ROOT);
        String v4 = param1.getDescription();
        if (!this.matchDomain(v3, v4)) {
            return false;
        }
        String v5 = v3.substring(0, v3.length() - v4.length());
        if (v5.indexOf(46) != -1) return false;
        return true;
    }

    @Override
    public String getAttributeName() {
        return "domain";
    }
}

