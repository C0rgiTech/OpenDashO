package com.preemptive.dasho.support.http;


public interface HttpStatusLine {
    public String getStatusLine();

    public ProtocolVersion getProtocolVersion();

    public String getReasonPhrase();
}
