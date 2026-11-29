package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.CookieAttributeHandler3;
import com.preemptive.dasho.HttpCookie;
import com.preemptive.dasho.HttpEndpoint2;
import com.preemptive.dasho.MalformedCookieException;
import com.preemptive.dasho.SetCookie;
import com.preemptive.dasho.TextPredicates;

public class PathAttributeHandler
implements CookieAttributeHandler3 {
    @Override
    public void parse(SetCookie param1, String param2) throws MalformedCookieException {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        param1.setPath(!TextPredicates.isNumeric(param2) ? param2 : "/");
    }

    @Override
    public void validate(HttpCookie param1, HttpEndpoint2 param2) throws MalformedCookieException {
    }

    public static boolean isPathMatch(String param0, String param1) {
        block8: {
            block7: {
                String v2 = param1;
                if (v2 == null) {
                    v2 = "/";
                }
                if (v2.length() > 1 && v2.endsWith("/")) {
                    v2 = v2.substring(0, v2.length() - 1);
                }
                if (!param0.startsWith(v2)) break block7;
                if (v2.equals("/")) {
                    return true;
                }
                if (param0.length() == v2.length()) {
                    return true;
                }
                if (param0.charAt(v2.length()) == '/') break block8;
            }
            return false;
        }
        return true;
    }

    @Override
    public boolean match(HttpCookie param1, HttpEndpoint2 param2) {
        ArgumentAssertions.checkNotNull(param1, "Cookie");
        ArgumentAssertions.checkNotNull(param2, "Cookie origin");
        return PathAttributeHandler.isPathMatch(param2.getPath(), param1.getPath());
    }

    @Override
    public String getAttributeName() {
        return "path";
    }
}

