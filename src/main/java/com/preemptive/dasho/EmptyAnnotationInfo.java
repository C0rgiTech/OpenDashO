package com.preemptive.dasho;

import com.preemptive.dasho.AttributeValue;
import com.preemptive.dasho.CookieSpecBase;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import java.util.Collections;
import java.util.List;

public class EmptyAnnotationInfo
extends CookieSpecBase {
    @Override
    public int getVersion() {
        return 0;
    }

    @Override
    public List<HttpCookie> parse(AttributeValue param1, HttpEndpoint2 param2) throws MalformedCookieException {
        return Collections.emptyList();
    }

    @Override
    public boolean matchCookie(HttpCookie param1, HttpEndpoint2 param2) {
        return false;
    }

    @Override
    public List<AttributeValue> formatCookies(List<HttpCookie> param1) {
        return Collections.emptyList();
    }

    @Override
    public AttributeValue getVersionHeader() {
        return null;
    }
}

