package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.http.server.SessionCache;
import com.preemptive.dasho.support.http.server.SessionHandler;

public interface SessionCacheFactory {
    public SessionCache createSessionCache(SessionHandler var1);
}
