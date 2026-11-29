package com.preemptive.dasho.support.logging;

import com.preemptive.dasho.support.http.HostPort2;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.InetAddress;
import java.util.Arrays;

public class ConnectTimeoutException
extends InterruptedIOException {
    private static final long serialVersionUID = -4816682903149535989L;
    private final HostPort2 host;

    public ConnectTimeoutException() {
        this.host = null;
    }

    public ConnectTimeoutException(String param1) {
        super(param1);
        this.host = null;
    }

    public ConnectTimeoutException(IOException param1, HostPort2 param2, InetAddress ... param3) {
        super("Connect to " + (param2 != null ? param2.asAuthority() : "remote host") + (param3 != null && param3.length > 0 ? " " + Arrays.asList(param3) : "") + (param1 != null && param1.getMessage() != null ? " failed: " + param1.getMessage() : " timed out"));
        this.host = param2;
        this.initCause(param1);
    }
}
