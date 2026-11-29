package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ClientCookie;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.CookieRestrictionViolationException;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.SetCookie;
import com.preemptive.dasho.SettableCookie;

public class CookieVersionAttributeHandler
implements CookieAttributeHandler3 {
    @Override
    public void parse(SetCookie param1, String param2) throws MalformedCookieException {
        int v3;
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        if (param2 == null) {
            throw new MalformedCookieException("Missing value for version attribute");
        }
        try {
            v3 = Integer.parseInt(param2);
        }
        catch (NumberFormatException numberFormatException) {
            v3 = -1;
        }
        if (v3 >= 0) {
            param1.setOptionCount(v3);
            return;
        }
        throw new MalformedCookieException("Invalid cookie version.");
    }

    @Override
    public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        if (param1 instanceof SettableCookie && param1 instanceof ClientCookie && !((ClientCookie)param1).containsAttribute("version")) {
            throw new CookieRestrictionViolationException("Violates RFC 2965. Version attribute is required.");
        }
    }

    @Override
    public boolean match(HttpCookie param1, HttpEndpoint2 param2) {
        return true;
    }

    @Override
    public String getAttributeName() {
        return "version";
    }
}

