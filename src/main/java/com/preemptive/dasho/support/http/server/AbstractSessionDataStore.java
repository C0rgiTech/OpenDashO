package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.http.NetworkAddress;
import com.preemptive.dasho.support.http.SessionData;
import com.preemptive.dasho.support.http.SessionStore;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.ContainerLifeCycle;

@ManagedObject
public abstract class AbstractSessionDataStore
extends ContainerLifeCycle
implements SessionStore {
    public static final Logger LOG = ResourceLoader.getNamedLogger("org.eclipse.jetty.server.session");
    public NetworkAddress sessionContext;
    public int gracePeriodSec = 3600;
    public long lastSet = 0L;
    public int savePeriodSec = 0;

    public abstract void doStore(String var1, SessionData var2, long var3) throws Exception;

    public abstract SessionData doLoad(String var1) throws Exception;

    public abstract Set<String> getSessionIds(Set<String> var1);

    @Override
    public void setSessionContext(NetworkAddress param1) throws Exception {
        if (this.isStarted()) {
            throw new IllegalStateException("Context set after SessionDataStore started");
        }
        this.sessionContext = param1;
    }

    @Override
    public SessionData getListener(String param1) throws Exception {
        if (!this.isStarted()) {
            throw new IllegalStateException("Not started");
        }
        AtomicReference v2 = new AtomicReference();
        AtomicReference v3 = new AtomicReference();
        Runnable v4 = () -> {
            try {
                v2.set(this.doLoad(param1));
            }
            catch (Exception v5) {
                v3.set(v5);
            }
        };
        this.sessionContext.runInContext(v4);
        if (v3.get() != null) {
            throw (Exception)v3.get();
        }
        return (SessionData)v2.get();
    }

    @Override
    public void putListener(final String param1, final SessionData param2) throws Exception {
        if (!this.isStarted()) {
            throw new IllegalStateException("Not started");
        }
        if (param2 == null) {
            return;
        }
        final AtomicReference v3 = new AtomicReference();
        Runnable v4 = new Runnable(){

            @Override
            public void run() {
                long v32;
                long v1 = param2.getCreated();
                long l = v32 = AbstractSessionDataStore.this.savePeriodSec <= 0 ? 0L : TimeUnit.SECONDS.toMillis(AbstractSessionDataStore.this.savePeriodSec);
                if (LOG.isDebugEnabled()) {
                    LOG.debug("Store: id={}, mdirty={}, dirty={}, lsave={}, period={}, elapsed={}", param1, param2.isReserved(), param2.isDirty(), param2.getCreated(), v32, System.currentTimeMillis() - v1);
                }
                if (!param2.isDirty() && v1 > 0L) {
                    if (!param2.isReserved()) return;
                    if (System.currentTimeMillis() - v1 < v32) return;
                }
                param2.setCreated(System.currentTimeMillis());
                try {
                    AbstractSessionDataStore.this.doStore(param1, param2, v1);
                    param2.clearAttributes();
                    return;
                }
                catch (Exception v5) {
                    param2.setCreated(v1);
                    v3.set(v5);
                    return;
                }
            }
        };
        this.sessionContext.runInContext(v4);
        if (v3.get() != null) {
            throw (Exception)v3.get();
        }
    }

    @Override
    public Set<String> filterCandidates(Set<String> param1) {
        if (!this.isStarted()) {
            throw new IllegalStateException("Not started");
        }
        try {
            Set<String> v2 = this.getSessionIds(param1);
            return v2;
        }
        finally {
            this.lastSet = System.currentTimeMillis();
        }
    }

    @Override
    public SessionData newSessionData(String param1, long param2, long param4, long param6, long param8) {
        return new SessionData(param1, this.sessionContext.getAddress(), this.sessionContext.getBindAddress(), param2, param4, param6, param8);
    }

    @Override
    public void doStart() throws Exception {
        if (this.sessionContext == null) {
            throw new IllegalStateException("No SessionContext");
        }
        super.doStart();
    }

    @ManagedAttribute(value="interval in secs to prevent too eager session scavenging", readonly=true)
    public int getGracePeriod() {
        return this.gracePeriodSec;
    }

    @Override
    public String toString() {
        return String.format("%s@%x[passivating=%b,graceSec=%d]", this.getClass().getName(), this.hashCode(), this.isSessionSerializationEnabled(), this.getGracePeriod());
    }
}
