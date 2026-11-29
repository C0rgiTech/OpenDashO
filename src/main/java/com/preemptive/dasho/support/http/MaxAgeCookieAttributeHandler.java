package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.logging.MalformedCookieException;
import java.util.Date;

public class MaxAgeCookieAttributeHandler
extends AcceptAllCookieSpec
implements CookieAttributeHandler3 {
    @Override
    public void parse(SetCookie param1, String param2) throws MalformedCookieException {
        int v3;
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        if (param2 == null) {
            throw new MalformedCookieException("Missing value for 'max-age' attribute");
        }
        try {
            v3 = Integer.parseInt(param2);
        }
        catch (NumberFormatException numberFormatException) {
            throw new MalformedCookieException("Invalid 'max-age' attribute: " + param2);
        }
        if (v3 < 0) {
            throw new MalformedCookieException("Negative 'max-age' attribute: " + param2);
        }
        param1.setExpiryDate(new Date(System.currentTimeMillis() + (long)v3 * 1000L));
    }

    @Override
    public String getAttributeName() {
        return "max-age";
    }
}
