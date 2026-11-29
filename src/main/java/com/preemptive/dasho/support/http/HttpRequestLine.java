package com.preemptive.dasho.support.http;


public interface HttpRequestLine {
    public ProtocolVersion getProtocolVersion();

    public int getStatusCode();

    public String getReasonPhrase();
}
