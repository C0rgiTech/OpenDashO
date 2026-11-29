package com.preemptive.dasho;

import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpContext;
import com.preemptive.dasho.HttpResponse3;
import com.preemptive.dasho.HttpRouteImpl;
import com.preemptive.dasho.ParseException;

public interface RouteExecutor {
    public HttpRouteImpl determineRoute(HostPort2 var1, HttpResponse3 var2, HttpContext var3) throws ParseException;
}

