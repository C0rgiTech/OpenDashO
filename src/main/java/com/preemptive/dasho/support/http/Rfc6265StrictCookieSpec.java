package com.preemptive.dasho.support.http;


public class Rfc6265StrictCookieSpec
extends DefaultParameterParser {
    public static final String[] DATE_FORMATS = new String[]{"EEE, dd MMM yyyy HH:mm:ss zzz", "EEE, dd-MMM-yy HH:mm:ss zzz", "EEE MMM d HH:mm:ss yyyy"};

    public Rfc6265StrictCookieSpec() {
        super(new PathAttributeHandler(), new CookieAttributeHandler2(), new MaxAgeCookieAttributeHandler(), new EndpointRuleMatcher(), new CookieExpiresHandler(DATE_FORMATS));
    }

    public Rfc6265StrictCookieSpec(CookieAttributeHandler3 ... param1) {
        super(param1);
    }

    public String toString() {
        return "rfc6265-strict";
    }
}
