package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.http.server.SessionHandler;

public interface SessionDataStoreFactory {
    public SessionStore createSessionDataStore(SessionHandler var1) throws Exception;
}
