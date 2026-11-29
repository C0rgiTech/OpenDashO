package com.preemptive.dasho;

import com.preemptive.dasho.ArgumentAssertions;
import com.preemptive.dasho.HttpLineGenerator;
import com.preemptive.dasho.HttpStatusLine;
import com.preemptive.dasho.ProtocolVersion;
import java.io.Serializable;

public class BasicRequestLine
implements HttpStatusLine,
Cloneable,
Serializable {
    private static final long serialVersionUID = 2810581718468737193L;
    private final ProtocolVersion protocolVersion;
    private final String method;
    private final String uri;

    public BasicRequestLine(String param1, String param2, ProtocolVersion param3) {
        this.method = ArgumentAssertions.checkNotNull(param1, "Method");
        this.uri = ArgumentAssertions.checkNotNull(param2, "URI");
        this.protocolVersion = ArgumentAssertions.checkNotNull(param3, "Version");
    }

    @Override
    public String getStatusLine() {
        return this.method;
    }

    @Override
    public ProtocolVersion getProtocolVersion() {
        return this.protocolVersion;
    }

    @Override
    public String getReasonPhrase() {
        return this.uri;
    }

    public String toString() {
        return HttpLineGenerator.INSTANCE.generateRequestLine(null, this).toString();
    }

    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
}

