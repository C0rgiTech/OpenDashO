package com.preemptive.dasho;

import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.UnsupportedSchemeException;

public interface SchemePortResolver {
    public int getPort(HostPort2 var1) throws UnsupportedSchemeException;
}

