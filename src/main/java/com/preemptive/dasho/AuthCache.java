package com.preemptive.dasho;

import com.preemptive.dasho.HostPort2;
import com.preemptive.dasho.HttpClientConnection2;

public interface AuthCache {
    public void putScheme(HostPort2 var1, HttpClientConnection2 var2);

    public HttpClientConnection2 getScheme(HostPort2 var1);

    public void evictScheme(HostPort2 var1);
}

