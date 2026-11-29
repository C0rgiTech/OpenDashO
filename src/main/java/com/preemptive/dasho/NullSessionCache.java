package com.preemptive.dasho;

import com.preemptive.dasho.AbstractSessionDataStore;
import com.preemptive.dasho.SessionData;
import java.util.Set;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;

@ManagedObject
public class NullSessionCache
extends AbstractSessionDataStore {
    @Override
    public SessionData doLoad(String param1) throws Exception {
        return null;
    }

    @Override
    public SessionData newSessionData(String param1, long param2, long param4, long param6, long param8) {
        return new SessionData(param1, this.sessionContext.getAddress(), this.sessionContext.getBindAddress(), param2, param4, param6, param8);
    }

    @Override
    public boolean hasListener(String param1) throws Exception {
        return true;
    }

    @Override
    public void doStore(String param1, SessionData param2, long param3) throws Exception {
    }

    @Override
    public Set<String> getSessionIds(Set<String> param1) {
        return param1;
    }

    @Override
    @ManagedAttribute(value="does this store serialize sessions", readonly=true)
    public boolean isSessionSerializationEnabled() {
        return false;
    }

    @Override
    public boolean containsSession(String param1) {
        return false;
    }
}

