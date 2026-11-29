package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.DefaultRoutePlanner;
import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.ParseException;
import com.preemptive.dasho.SchemePortResolver;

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

