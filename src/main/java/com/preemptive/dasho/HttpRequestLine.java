package com.preemptive.dasho;

import com.preemptive.dasho.ProtocolVersion;

public interface HttpRequestLine {
    public ProtocolVersion getProtocolVersion();

    public int getStatusCode();

    public String getReasonPhrase();
}

