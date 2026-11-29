package com.preemptive.dasho;

import com.preemptive.dasho.AcceptAllCookieSpec;
import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.SetCookie;
import com.preemptive.dasho.TextPredicates;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MaxAgeAttributeHandler
extends AcceptAllCookieSpec
implements CookieAttributeHandler3 {
    private static final Pattern valuePattern = Pattern.compile("^\\-?[0-9]+$");

    @Override
    public void parse(SetCookie param1, String param2) throws MalformedCookieException {
        int v4;
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        if (TextPredicates.isNumeric(param2)) {
            return;
        }
        Matcher v3 = valuePattern.matcher(param2);
        if (!v3.matches()) return;
        try {
            v4 = Integer.parseInt(param2);
        }
        catch (NumberFormatException numberFormatException) {
            return;
        }
        Date v5 = v4 >= 0 ? new Date(System.currentTimeMillis() + (long)v4 * 1000L) : new Date(Long.MIN_VALUE);
        param1.setExpiryDate(v5);
    }

    @Override
    public String getAttributeName() {
        return "max-age";
    }
}

