package com.preemptive.dasho;

import com.preemptive.dasho.HostPort;
import com.preemptive.dasho.HttpException;
import com.preemptive.dasho.HttpFieldHeader;
import org.eclipse.jetty.http.HttpHeader;

public class HostPortHttpField
extends HttpFieldHeader {
    public final HostPort hostPort;

    public HostPortHttpField(String param1) {
        this(HttpHeader.HOST, HttpHeader.HOST.getHeaderName(), param1);
    }

    public HostPortHttpField(HttpHeader param1, String param2, String param3) {
        super(param1, param2, param3);
        try {
            this.hostPort = new HostPort(param3);
            return;
        }
        catch (Exception v4) {
            throw new HttpException(400, "Bad HostPort", v4);
        }
    }

    public String getHost() {
        return this.hostPort.getHost();
    }

    public int getPort() {
        return this.hostPort.getPort();
    }

    public HostPort getHostPort() {
        return this.hostPort;
    }
}

