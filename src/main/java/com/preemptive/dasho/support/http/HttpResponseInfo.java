package com.preemptive.dasho.support.http;

import java.util.Hashtable;

public class HttpResponseInfo {
    public final int statusCode;
    public final Hashtable headers;
    public final String body;

    public HttpResponseInfo(int param1, Hashtable param2, String param3) {
        this.statusCode = param1;
        this.headers = param2 == null ? new Hashtable() : param2;
        this.body = param3 == null ? "" : param3;
    }
}
