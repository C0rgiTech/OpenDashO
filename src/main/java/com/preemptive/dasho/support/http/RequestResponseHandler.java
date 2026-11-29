package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.http.server.HttpResponse2;
import com.preemptive.dasho.support.http.server.Request;

public interface RequestResponseHandler {
    public void handle(Request var1, HttpResponse2 var2);
}
