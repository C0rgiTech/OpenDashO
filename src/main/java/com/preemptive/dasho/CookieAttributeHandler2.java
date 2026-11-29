package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ClientCookie;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.CookieRestrictionViolationException;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.IpAddressFormat;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.SetCookie;
import com.preemptive.dasho.TextPredicates;
import java.util.Locale;

public class CookieAttributeHandler2
implements CookieAttributeHandler3 {
    @Override
    public void parse(SetCookie param1, String param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        if (TextPredicates.isNumeric(param2)) {
            throw new MalformedCookieException("Blank or null value for domain attribute");
        }
        if (param2.endsWith(".")) {
            return;
        }
        String v3 = param2;
        if (v3.startsWith(".")) {
            v3 = v3.substring(1);
        }
        v3 = v3.toLowerCase(Locale.ROOT);
        param1.setDomain(v3);
    }

    @Override
    public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        String v3 = param2.getHost();
        String v4 = param1.getDescription();
        if (v4 == null) {
            throw new CookieRestrictionViolationException("Cookie 'domain' may not be null");
        }
        if (v3.equals(v4) || CookieAttributeHandler2.matchDomain(v4, v3)) {
            return;
        }
        throw new CookieRestrictionViolationException("Illegal 'domain' attribute \"" + v4 + "\". Domain of origin: \"" + v3 + "\"");
    }

    public static boolean matchDomain(String param0, String param1) {
        if (IpAddressFormat.isIPv4Address(param1)) return false;
        if (IpAddressFormat.isIPv6Address(param1)) {
            return false;
        }
        String v2 = param0.startsWith(".") ? param0.substring(1) : param0;
        if (!param1.endsWith(v2)) return false;
        int v3 = param1.length() - v2.length();
        if (v3 != 0) {
            if (v3 <= 1) return false;
            if (param1.charAt(v3 - 1) != '.') return false;
            return true;
        }
        return true;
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
        if (v4.startsWith(".")) {
            v4 = v4.substring(1);
        }
        if (v3.equals(v4 = v4.toLowerCase(Locale.ROOT))) {
            return true;
        }
        if (param1 instanceof ClientCookie && ((ClientCookie)param1).containsAttribute("domain")) {
            return CookieAttributeHandler2.matchDomain(v4, v3);
        }
        return false;
    }

    @Override
    public String getAttributeName() {
        return "domain";
    }
}

