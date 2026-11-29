package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.http.NetworkAddress;
import com.preemptive.dasho.support.http.SessionStore;
import java.util.Set;
import javax.servlet.http.HttpServletRequest;
import org.eclipse.jetty.util.component.LifeCycle;

public interface SessionCache
extends LifeCycle {
    public void setSessionDataStore(NetworkAddress var1);

    public void shutdown();

    public Session newSessionFromRequest(HttpServletRequest var1, String var2, long var3, long var5);

    @Deprecated
    default public Session newSession(String param1, String param2) throws Exception {
        return null;
    }

    default public Session newSessionWithTimestamps(String param1, String param2, String param3, String param4) throws Exception {
        return this.newSession(param1, param2);
    }

    public void addSessionToCache(String var1, Session var2) throws Exception;

    public Session getManagedSession(String var1) throws Exception;

    public void putSession(String var1, Session var2) throws Exception;

    public void removeSessionFromCache(Session var1) throws Exception;

    public boolean isSessionIdValid(String var1) throws Exception;

    public Session getSessionFromCache(String var1) throws Exception;

    public Set<String> evictIdleSessions(Set<String> var1);

    public void evictSession(Session var1);

    public void setSessionIdManager(SessionStore var1);

    public int getMaxCookieAge();
}
