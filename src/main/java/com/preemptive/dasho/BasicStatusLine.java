package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.HttpLineGenerator;
import com.preemptive.dasho.HttpRequestLine;
import com.preemptive.dasho.ProtocolVersion;
import java.io.Serializable;

public class BasicStatusLine
implements HttpRequestLine,
Cloneable,
Serializable {
    private static final long serialVersionUID = -2443303766890459269L;
    private final ProtocolVersion protocolVersion;
    private final int statusCode;
    private final String reasonPhrase;

    public BasicStatusLine(ProtocolVersion param1, int param2, String param3) {
        this.protocolVersion = ArgumentAssertions.checkNotNull(param1, "Version");
        this.statusCode = ArgumentAssertions.checkNonNegativeInt(param2, "Status code");
        this.reasonPhrase = param3;
    }

    @Override
    public int getStatusCode() {
        return this.statusCode;
    }

    @Override
    public ProtocolVersion getProtocolVersion() {
        return this.protocolVersion;
    }

    @Override
    public String getReasonPhrase() {
        return this.reasonPhrase;
    }

    public String toString() {
        return HttpLineGenerator.INSTANCE.generateStatusLine(null, this).toString();
    }

    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}

