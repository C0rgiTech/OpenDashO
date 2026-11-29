package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.http.HttpVersion;
import org.eclipse.jetty.http.HttpHeader;

public interface HttpFieldPreEncoder {
    public HttpVersion getHttpVersion();

    public byte[] getEncodedField(HttpHeader var1, String var2, String var3);
}
