package com.preemptive.dasho;

import com.preemptive.dasho.AcceptAllCookieSpec;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.CookieRestrictionViolationException;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.SetCookie;

public class VersionAttributeHandler
extends AcceptAllCookieSpec
implements CookieAttributeHandler3 {
    @Override
    public void parse(SetCookie param1, String param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        if (param2 == null) {
            throw new MalformedCookieException("Missing value for version attribute");
        }
        if (param2.trim().isEmpty()) {
            throw new MalformedCookieException("Blank value for version attribute");
        }
        try {
            param1.setOptionCount(Integer.parseInt(param2));
            return;
        }
        catch (NumberFormatException v3) {
            throw new MalformedCookieException("Invalid version: " + v3.getMessage());
        }
    }

    @Override
    public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        if (param1.getOptionCount() < 0) {
            throw new CookieRestrictionViolationException("Cookie version may not be negative");
        }
    }

    @Override
    public String getAttributeName() {
        return "version";
    }
}

