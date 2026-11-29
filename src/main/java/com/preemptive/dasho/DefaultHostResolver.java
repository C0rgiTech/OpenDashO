package com.preemptive.dasho;

import com.preemptive.dasho.HostResolver2;
import java.net.InetAddress;
import java.net.UnknownHostException;

public class DefaultHostResolver
implements HostResolver2 {
    public static final DefaultHostResolver INSTANCE = new DefaultHostResolver();

    @Override
    public InetAddress[] resolveHost(String param1) throws UnknownHostException {
        return InetAddress.getAllByName(param1);
    }
}

