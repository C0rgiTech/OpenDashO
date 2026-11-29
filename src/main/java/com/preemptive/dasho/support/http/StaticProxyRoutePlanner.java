package com.preemptive.dasho.support.http;

import com.preemptive.dasho.app.ArgumentAssertions;
import com.preemptive.dasho.support.logging.ParseException;

public class StaticProxyRoutePlanner
extends DefaultRoutePlanner {
    private final HostPort2 proxyHost;

    public StaticProxyRoutePlanner(HostPort2 param1, SchemePortResolver param2) {
        super(param2);
        this.proxyHost = ArgumentAssertions.checkNotNull(param1, "Proxy host");
    }

    @Override
    public HostPort2 determineProxy(HostPort2 param1, HttpResponse3 param2, HttpContext param3) throws ParseException {
        return this.proxyHost;
    }
}
