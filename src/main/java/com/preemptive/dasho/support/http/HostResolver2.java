package com.preemptive.dasho.support.http;

import java.net.InetAddress;
import java.net.UnknownHostException;

public interface HostResolver2 {
    public InetAddress[] resolveHost(String var1) throws UnknownHostException;
}
