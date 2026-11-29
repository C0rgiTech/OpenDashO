package com.preemptive.dasho;

import com.preemptive.dasho.AcceptAllCookieSpec;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.DateUtils;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.SetCookie;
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

