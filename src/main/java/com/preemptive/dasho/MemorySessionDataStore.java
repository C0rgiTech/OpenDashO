package com.preemptive.dasho;

import com.preemptive.dasho.Logger;
import com.preemptive.dasho.RequestCounters;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.Session;
import com.preemptive.dasho.SessionData;
import com.preemptive.dasho.SessionHandler;
import com.preemptive.dasho.SessionHandler2;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import javax.servlet.http.HttpServletRequest;
import org.eclipse.jetty.util.annotation.ManagedObject;

@ManagedObject
public class MemorySessionDataStore
extends SessionHandler2 {
    private static final Logger LOG = ResourceLoader.getNamedLogger("org.eclipse.jetty.server.session");
    public ConcurrentHashMap<String, Session> sessionDataById = new ConcurrentHashMap();
    private final RequestCounters sessionCounter = new RequestCounters();

    public MemorySessionDataStore(SessionHandler param1) {
        super(param1);
    }

    @Override
    public Session getSessionById(String param1) {
        if (param1 == null) {
            return null;
        }
        return this.sessionDataById.get(param1);
    }

    @Override
    public Session storeSessionData(String param1, Session param2) {
        Session v3 = this.sessionDataById.putIfAbsent(param1, param2);
        if (v3 == null) {
            this.sessionCounter.recordRequest();
        }
        return v3;
    }

    @Override
    public Session computeIfAbsent(String param1, Function<String, Session> param22) {
        return this.sessionDataById.computeIfAbsent(param1, param2 -> {
            Session v3 = (Session)param22.apply((String)param2);
            if (v3 != null) {
                this.sessionCounter.recordRequest();
            }
            return v3;
        });
    }

    @Override
    public Session deleteSessionData(String param1) {
        Session v2 = this.sessionDataById.remove(param1);
        if (v2 != null) {
            this.sessionCounter.recordRelease();
        }
        return v2;
    }

    @Override
    public void shutdown() {
        if (MemorySessionDataStore.LOG.isDebugEnabled()) {
            MemorySessionDataStore.LOG.debug("Shutdown sessions, invalidating = {}", new Object[]{this.isUsingCookies()});
        }
        int v1 = 100;
        while (!this.sessionDataById.isEmpty()) {
            int v0 = v1;
            v1 += -1;
            if (v0 <= 0) break;
            for (Session v3 : this.sessionDataById.values()) {
                if (this.isUsingCookies()) {
                    try {
                        v3.invalidate();
                    }
                    catch (Exception v4) {
                        MemorySessionDataStore.LOG.fatal(v4);
                    }
                } else {
                    if (this.sessionIdManager.isSessionSerializationEnabled()) {
                        v3.notifyActivationListeners();
                    }
                    try {
                        this.sessionIdManager.putListener(v3.getId(), v3.getSessionData());
                    }
                    catch (Exception v4) {
                        MemorySessionDataStore.LOG.debug(v4);
                    }
                    this.deleteSessionData(v3.getId());
                    v3.setNew(false);
                }
            }
        }
    }
    @Override
   public Session newSessionDataWithRequest(HttpServletRequest param1, SessionData param2) {
      return new Session(this.getSessionDataStore(), param1, param2);
   }

    @Override
   public Session newSessionData(SessionData param1) {
      return new Session(this.getSessionDataStore(), param1);
   }
}

