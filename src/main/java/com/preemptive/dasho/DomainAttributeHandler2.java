package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.CookieAttributeHandler2;
import com.preemptive.dasho.CookieRestrictionViolationException;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.SetCookie;
import com.preemptive.dasho.TextPredicates;
import java.util.Locale;
import java.util.StringTokenizer;

public class DomainAttributeHandler2
extends CookieAttributeHandler2 {
    @Override
    public void parse(SetCookie param1, String param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        if (TextPredicates.isNumeric(param2)) {
            throw new MalformedCookieException("Blank or null value for domain attribute");
        }
        param1.setDomain(param2);
    }

    @Override
    public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
        String v4;
        String v3 = param2.getHost();
        if (!v3.equals(v4 = param1.getDescription()) && !CookieAttributeHandler2.matchDomain(v4, v3)) {
            throw new CookieRestrictionViolationException("Illegal domain attribute \"" + v4 + "\". Domain of origin: \"" + v3 + "\"");
        }
        if (!v3.contains(".")) return;
        int v5 = new StringTokenizer(v4, ".").countTokens();
        if (DomainAttributeHandler2.isSpecialDomain(v4)) {
            if (v5 >= 2) return;
            throw new CookieRestrictionViolationException("Domain attribute \"" + v4 + "\" violates the Netscape cookie specification for " + "special domains");
        }
        if (v5 >= 3) return;
        throw new CookieRestrictionViolationException("Domain attribute \"" + v4 + "\" violates the Netscape cookie specification");
    }

    private static boolean isSpecialDomain(String param0) {
        String v1 = param0.toUpperCase(Locale.ROOT);
        return v1.endsWith(".COM") || v1.endsWith(".EDU") || v1.endsWith(".NET") || v1.endsWith(".GOV") || v1.endsWith(".MIL") || v1.endsWith(".ORG") || v1.endsWith(".INT");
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
        return v3.endsWith(v4);
    }

    @Override
    public String getAttributeName() {
        return "domain";
    }
}

