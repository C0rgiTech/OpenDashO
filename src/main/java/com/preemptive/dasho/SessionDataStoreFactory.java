package com.preemptive.dasho;

import com.preemptive.dasho.SessionHandler;
import com.preemptive.dasho.SessionStore;

public interface SessionDataStoreFactory {
    public SessionStore createSessionDataStore(SessionHandler var1) throws Exception;
}

