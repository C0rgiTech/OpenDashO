package com.preemptive.dasho;

import com.preemptive.dasho.HostPort2;
import java.net.InetAddress;

public interface ConnectionEndpoint {
    public HostPort2 getHost();

    public InetAddress getLocalAddress();

    public int getPort();

    public HostPort2 getHostByPort(int var1);

    public HostPort2 getLocalHost();

    public boolean isSecure();

    public boolean isTunnelled();

    public boolean isUnixDomain();

    public static enum ConnectionKind {
        PLAIN,
        LAYERED;

    }

    public static enum AddressType {
        PLAIN,
        TUNNELLED;

    }
}

