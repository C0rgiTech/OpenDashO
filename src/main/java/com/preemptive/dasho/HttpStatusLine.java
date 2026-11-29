package com.preemptive.dasho;

import com.preemptive.dasho.ProtocolVersion;

public interface HttpStatusLine {
    public String getStatusLine();

    public ProtocolVersion getProtocolVersion();

    public String getReasonPhrase();
}

