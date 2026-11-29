package com.preemptive.dasho;

import com.preemptive.dasho.SessionCache;
import com.preemptive.dasho.SessionHandler;

public interface SessionCacheFactory {
    public SessionCache createSessionCache(SessionHandler var1);
}

