package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.time.DateUtils;
import com.preemptive.dasho.support.logging.MalformedCookieException;
import java.util.Date;

public class CookieExpiresHandler
extends AcceptAllCookieSpec
implements CookieAttributeHandler3 {
    private final String[] DATE_PATTERNS;

    public CookieExpiresHandler(String[] param1) {
        ArgumentAssertions.checkNotNull(param1, "Array of date patterns");
        this.DATE_PATTERNS = (String[])param1.clone();
    }

    @Override
    public void parse(SetCookie param1, String param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        if (param2 == null) {
            throw new MalformedCookieException("Missing value for 'expires' attribute");
        }
        Date v3 = DateUtils.parseDate(param2, this.DATE_PATTERNS);
        if (v3 == null) {
            throw new MalformedCookieException("Invalid 'expires' attribute: " + param2);
        }
        param1.setExpiryDate(v3);
    }

    @Override
    public String getAttributeName() {
        return "expires";
    }
}
