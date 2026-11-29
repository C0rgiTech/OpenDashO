package com.preemptive.dasho.support.http;


public class LaxCookieSpec
extends DefaultParameterParser {
    public LaxCookieSpec() {
        super(new PathAttributeHandler(), new CookieAttributeHandler2(), new MaxAgeAttributeHandler(), new EndpointRuleMatcher(), new ExpiresAttributeHandler());
    }

    public LaxCookieSpec(CookieAttributeHandler3 ... param1) {
        super(param1);
    }

    public String toString() {
        return "rfc6265-lax";
    }
}
