package com.preemptive.dasho.support.http.auth;

import com.preemptive.dasho.project.rules.AbstractNamedElement;
import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.http.AttributeValue;
import com.preemptive.dasho.support.text.CharsetWhitespaceUtil;
import com.preemptive.dasho.support.http.FormattedHeader;
import com.preemptive.dasho.support.io.GrowableCharBuffer;
import com.preemptive.dasho.support.http.HttpContext;
import com.preemptive.dasho.support.http.HttpResponse3;
import com.preemptive.dasho.support.http.ProxyDirection;
import com.preemptive.dasho.support.http.SessionTransport;
import java.util.Locale;

public abstract class AuthSchemeHeaderParser
implements SessionTransport {
    public ProxyDirection schemeType;

    @Override
    public void processChallenge(AttributeValue param1) throws AuthenticationException {
        int v4;
        GrowableCharBuffer v3;
        ArgumentAssertions.checkNotNull(param1, "Header");
        String v2 = param1.getName();
        if (v2.equalsIgnoreCase("WWW-Authenticate")) {
            this.schemeType = ProxyDirection.TARGET;
        } else {
            if (!v2.equalsIgnoreCase("Proxy-Authenticate")) {
                throw new AuthenticationException("Unexpected header name: " + v2);
            }
            this.schemeType = ProxyDirection.PROXY;
        }
        if (param1 instanceof FormattedHeader) {
            v3 = ((FormattedHeader)param1).getBuffer();
            v4 = ((FormattedHeader)param1).getValuePos();
        } else {
            String v5 = param1.getValue();
            if (v5 == null) {
                throw new AuthenticationException("Header value is null");
            }
            v3 = new GrowableCharBuffer(v5.length());
            v3.appendString(v5);
            v4 = 0;
        }
        while (v4 < v3.length() && CharsetWhitespaceUtil.isWhitespace(v3.charAt(v4))) {
            ++v4;
        }
        int v5 = v4;
        while (v4 < v3.length() && !CharsetWhitespaceUtil.isWhitespace(v3.charAt(v4))) {
            ++v4;
        }
        String v6 = v3.substring(v5, v4);
        if (!v6.equalsIgnoreCase(this.getSchemeName())) {
            throw new AuthenticationException("Invalid scheme identifier: " + v6);
        }
        this.parseChallengeElement(v3, v4, v3.length());
    }

    @Override
    public AttributeValue authenticateWithContext(Credentials2 param1, HttpResponse3 param2, HttpContext param3) throws AbstractNamedElement {
        return this.authenticate(param1, param2);
    }

    public abstract void parseChallengeElement(GrowableCharBuffer var1, int var2, int var3) throws AuthenticationException;

    public boolean isProxy() {
        return this.schemeType != null && this.schemeType == ProxyDirection.PROXY;
    }

    public String toString() {
        String v1 = this.getSchemeName();
        return v1 != null ? v1.toUpperCase(Locale.ROOT) : super.toString();
    }
}
