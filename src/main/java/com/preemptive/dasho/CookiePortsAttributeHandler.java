package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.ClientCookie;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.CookieRestrictionViolationException;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.SetCookie;
import com.preemptive.dasho.SettableCookie;
import java.util.StringTokenizer;

public class CookiePortsAttributeHandler
implements CookieAttributeHandler3 {
    private static int[] parsePorts(String param0) throws MalformedCookieException {
        StringTokenizer v1 = new StringTokenizer(param0, ",");
        int[] v2 = new int[v1.countTokens()];
        try {
            int v3 = 0;
            while (v1.hasMoreTokens()) {
                v2[v3] = Integer.parseInt(v1.nextToken().trim());
                if (v2[v3] < 0) throw new MalformedCookieException("Invalid Port attribute.");
                ++v3;
            }
            return v2;
        }
        catch (NumberFormatException v3) {
            throw new MalformedCookieException("Invalid Port attribute: " + v3.getMessage());
        }
    }

    private static boolean containsPort(int param0, int[] param1) {
        boolean v2 = false;
        int v3 = param1.length;
        int v4 = 0;
        while (v4 < v3) {
            int v5 = param1[v4];
            if (param0 == v5) {
                return true;
            }
            ++v4;
        }
        return v2;
    }

    @Override
    public void parse(SetCookie param1, String param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        if (param1 instanceof SettableCookie) {
            SettableCookie v3 = (SettableCookie)param1;
            if (param2 != null && !param2.trim().isEmpty()) {
                int[] v4 = CookiePortsAttributeHandler.parsePorts(param2);
                v3.setIdentifierValues(v4);
            }
        }
    }

    @Override
    public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        int v3 = param2.getPort();
        if (param1 instanceof ClientCookie && ((ClientCookie)param1).containsAttribute("port") && !CookiePortsAttributeHandler.containsPort(v3, param1.getIdentifierValues())) {
            throw new CookieRestrictionViolationException("Port attribute violates RFC 2965: Request port not found in cookie's port list.");
        }
    }

    @Override
    public boolean match(HttpCookie param1, HttpEndpoint2 param2) {
        block5: {
            block4: {
                ArgumentAssertions.checkNotNull(param1, "Cookie");
                ArgumentAssertions.checkNotNull(param2, "Cookie origin");
                int v3 = param2.getPort();
                if (!(param1 instanceof ClientCookie) || !((ClientCookie)param1).containsAttribute("port")) break block4;
                if (param1.getIdentifierValues() == null) {
                    return false;
                }
                if (!CookiePortsAttributeHandler.containsPort(v3, param1.getIdentifierValues())) break block5;
            }
            return true;
        }
        return false;
    }

    @Override
    public String getAttributeName() {
        return "port";
    }
}

