package com.preemptive.dasho.support.http;

public final class NetworkHostInfo {
    public final String hostName;
    public final String hostAddress;
    public final byte[] rawAddress;

    public NetworkHostInfo(String param1, String param2, byte[] param3) {
        this.hostName = param1;
        this.hostAddress = param2;
        this.rawAddress = param3;
    }
}
