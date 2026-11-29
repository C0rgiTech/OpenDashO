package com.preemptive.dasho;

import com.preemptive.dasho.HttpVersion;
import org.eclipse.jetty.http.HttpHeader;

public interface HttpFieldPreEncoder {
    public HttpVersion getHttpVersion();

    public byte[] getEncodedField(HttpHeader var1, String var2, String var3);
}

