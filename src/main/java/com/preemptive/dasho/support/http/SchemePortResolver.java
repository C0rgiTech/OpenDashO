package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.logging.UnsupportedSchemeException;

public interface SchemePortResolver {
    public int getPort(HostPort2 var1) throws UnsupportedSchemeException;
}
