package com.preemptive.dasho;

import com.preemptive.dasho.HostPort2;
import java.io.IOException;
import java.net.ConnectException;
import java.net.InetAddress;
import java.util.Arrays;

public class ConnectionRefusedException
extends ConnectException {
    private static final long serialVersionUID = -3194482710275220224L;
    private final HostPort2 host;

    public ConnectionRefusedException(IOException param1, HostPort2 param2, InetAddress ... param3) {
        super("Connect to " + (param2 != null ? param2.asAuthority() : "remote host") + (param3 != null && param3.length > 0 ? " " + Arrays.asList(param3) : "") + (param1 != null && param1.getMessage() != null ? " failed: " + param1.getMessage() : " refused"));
        this.host = param2;
        this.initCause(param1);
    }
}

