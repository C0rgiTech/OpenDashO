package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.ParseException;

public interface RouteExecutor {
    public HttpRouteImpl determineRoute(HostPort2 var1, HttpResponse3 var2, HttpContext var3) throws ParseException;
}
