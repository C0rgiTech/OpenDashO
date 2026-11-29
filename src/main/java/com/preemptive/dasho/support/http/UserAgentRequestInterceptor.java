package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.logging.ParseException;
import java.io.IOException;

public class UserAgentRequestInterceptor
implements ChannelVisitor {
    private final String userAgent;

    public UserAgentRequestInterceptor(String param1) {
        this.userAgent = param1;
    }

    public UserAgentRequestInterceptor() {
        this(null);
    }

    @Override
    public void process(HttpResponse3 param1, HttpContext param2) throws ParseException, IOException {
        ArgumentAssertions.checkNotNull(param1, "HTTP request");
        if (param1.containsHeader("User-Agent")) return;
        String v3 = null;
        PropertyStore v4 = param1.getParams();
        if (v4 != null) {
            v3 = (String)v4.getParameter("http.useragent");
        }
        if (v3 == null) {
            v3 = this.userAgent;
        }
        if (v3 == null) return;
        param1.setAttribute("User-Agent", v3);
    }
}
