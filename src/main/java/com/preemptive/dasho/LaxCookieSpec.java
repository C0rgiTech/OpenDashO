package com.preemptive.dasho;

import com.preemptive.dasho.CookieAttributeHandler2;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.DefaultParameterParser;
import com.preemptive.dasho.EndpointRuleMatcher;
import com.preemptive.dasho.ExpiresAttributeHandler;
import com.preemptive.dasho.MaxAgeAttributeHandler;
import com.preemptive.dasho.PathAttributeHandler;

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

