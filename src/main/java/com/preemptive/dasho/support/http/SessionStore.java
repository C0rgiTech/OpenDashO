package com.preemptive.dasho.support.http;

import com.preemptive.dasho.support.http.server.EventListenerContainer;
import java.util.Set;

public interface SessionStore
extends EventListenerContainer {
    public SessionData newSessionData(String var1, long var2, long var4, long var6, long var8);

    public Set<String> filterCandidates(Set<String> var1);

    public boolean isSessionSerializationEnabled();

    public boolean containsSession(String var1) throws Exception;
}
