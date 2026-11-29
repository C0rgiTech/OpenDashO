package com.preemptive.dasho;

import com.preemptive.dasho.Logger;
import com.preemptive.dasho.NetworkAddress;
import com.preemptive.dasho.ProcessingException;
import com.preemptive.dasho.ReentrantLockGuard;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.Session;
import com.preemptive.dasho.SessionCache;
import com.preemptive.dasho.SessionData;
import com.preemptive.dasho.SessionHandler;
import com.preemptive.dasho.SessionStore;
import com.preemptive.dasho.StringCache;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import javax.servlet.http.HttpServletRequest;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.ContainerLifeCycle;

@ManagedObject
public abstract class SessionHandler2
extends ContainerLifeCycle
implements SessionCache {
    public static final Logger sessionContext = ResourceLoader.getNamedLogger("org.eclipse.jetty.server.session");
    public SessionStore sessionIdManager;
    public final SessionHandler sessionDataStore;
    public NetworkAddress sessionCache;
    public int maxCookieAge = -1;
    public boolean httpOnly = false;
    public boolean secureRequestOnly;
    public boolean usingCookies;
    public boolean checkRemoteSessionEncoding;
    public boolean saveOnCreate;

    public abstract Session newSessionData(SessionData var1);

    public abstract Session newSessionDataWithRequest(HttpServletRequest var1, SessionData var2);

    public abstract Session getSessionById(String var1);

    public abstract Session storeSessionData(String var1, Session var2);

    public abstract Session computeIfAbsent(String var1, Function<String, Session> var2);

    public abstract Session deleteSessionData(String var1);

    public SessionHandler2(SessionHandler param1) {
        this.sessionDataStore = param1;
    }

    public SessionHandler getSessionDataStore() {
        return this.sessionDataStore;
    }

    @Override
    public void setSessionDataStore(NetworkAddress param1) {
        if (this.isStarted()) {
            throw new IllegalStateException("Context set after session store started");
        }
        this.sessionCache = param1;
    }

    @Override
    public void doStart() throws Exception {
        if (this.sessionIdManager == null) {
            throw new IllegalStateException("No session data store configured");
        }
        if (this.sessionDataStore == null) {
            throw new IllegalStateException("No session manager");
        }
        if (this.sessionCache != null) {
            this.sessionIdManager.setSessionContext(this.sessionCache);
            super.doStart();
            return;
        }
        throw new IllegalStateException("No ContextId");
    }

    @Override
    public void doStop22() throws Exception {
        this.sessionIdManager.stop();
        super.doStop22();
    }

    @Override
    public void setSessionIdManager(SessionStore param1) {
        this.updateBean(this.sessionIdManager, param1);
        this.sessionIdManager = param1;
    }

    @Override
    @ManagedAttribute(value="session eviction policy", readonly=true)
    public int getMaxCookieAge() {
        return this.maxCookieAge;
    }

    @ManagedAttribute(value="immediately save new sessions", readonly=true)
    public boolean isHttpOnly() {
        return this.httpOnly;
    }

    @ManagedAttribute(value="delete unreadable stored sessions", readonly=true)
    public boolean isSecureRequestOnly() {
        return this.usingCookies;
    }

    @Override
    public Session getManagedSession(String param1) throws Exception {
        return this.checkSession(param1, true);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public Session checkSession(String param1, boolean param2) throws Exception {
      var v4 = new AtomicReference();
      Session v3 = this.computeIfAbsent(param1, param3 -> {
         if (sessionContext.isDebugEnabled()) {
            sessionContext.debug("Session {} not found locally in {}, attempting to load", param1, this);
         }

         try {
            var v4x = this.findSession(param3);
            if (v4x != null) {
               var v5x = v4x.getLock();

               try {
                  v4x.setNew(true);
               } catch (Throwable var9x) {
                  if (v5x != null) {
                     try {
                        v5x.close();
                     } catch (Throwable var8) {
                        var9x.addSuppressed(var8);
                     }
                  }

                  throw var9x;
               }

               if (v5x != null) {
                  v5x.close();
               }
            } else if (sessionContext.isDebugEnabled()) {
               sessionContext.debug("Session {} not loaded by store", param1);
            }

            return v4x;
         } catch (Exception var10x) {
            v4.set(var10x);
            return null;
         }
      });
      var v5 = (Exception)v4.get();
      if (v5 != null) {
         throw v5;
      } else if (v3 != null) {
         var v6 = v3.getLock();

         label77: {
            try {
               if (!v3.isRenewed()) {
                  if (sessionContext.isDebugEnabled()) {
                     sessionContext.debug("Non-resident session {} in cache", param1);
                  }

                  Object v7 = null;
                  break label77;
               }

               if (param2) {
                  v3.bumpAccessed();
               }
            } catch (Throwable var10) {
               if (v6 != null) {
                  try {
                     v6.close();
                  } catch (Throwable var9) {
                     var10.addSuppressed(var9);
                  }
               }

               throw var10;
            }

            if (v6 != null) {
               v6.close();
            }

            return v3;
         }

         if (v6 != null) {
            v6.close();
         }

         return null;
      } else {
         return v3;
      }
   }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final Session findSession(String param1) throws Exception {
        SessionData v2;
        if (this.sessionIdManager == null) {
            return null;
        }
        try {
            v2 = this.sessionIdManager.getListener(param1);
        }
        catch (ProcessingException v42) {
            if (!this.isSecureRequestOnly()) throw v42;
            return null;
        }
        if (v2 == null) {
            return null;
        }
        v2.setLastNode(this.sessionCache.getHostName());
        return this.newSessionData(v2);
    }

    @Override
    public void addSessionToCache(String param1, Session param2) throws Exception {
        ReentrantLockGuard.LockHandle v3;
        block7: {
            if (param1 == null || param2 == null) {
                throw new IllegalArgumentException("Add key=" + param1 + " session=" + (param2 == null ? "null" : param2.getId()));
            }
            v3 = param2.getLock();
            try {
                if (param2.getSessionHandler() == null) {
                    throw new IllegalStateException("Session " + param1 + " is not managed");
                }
                break block7;
            }
            finally {
            if (v3 != null) v3.close();
        }
        }
        if (!param2.isIdle()) {
            throw new IllegalStateException("Session " + param1 + " is not valid");
        }
        if (this.storeSessionData(param1, param2) != null) throw new IllegalStateException("Session " + param1 + " already in cache");
        param2.setNew(true);
        param2.bumpAccessed();
        if (v3 == null) return;
        v3.close();
    }

    @Override
    public void removeSessionFromCache(Session param1) throws Exception {
        ReentrantLockGuard.LockHandle v2;
        block9: {
            block10: {
                if (param1 == null) {
                    return;
                }
                v2 = param1.getLock();
                try {
                    if (!param1.isIdle() || !param1.getSessionData().isDirty()) break block9;
                    break block10;
                }
                finally {
            if (v2 != null) v2.close();
        }
            }
            if (this.checkRemoteSessionEncoding) {
                if (sessionContext.isDebugEnabled()) {
                    sessionContext.debug("Flush session {} on response commit", param1);
                }
                if (!this.sessionIdManager.isSessionSerializationEnabled()) {
                    this.sessionIdManager.putListener(param1.getId(), param1.getSessionData());
                } else {
                    param1.notifyActivationListeners();
                    this.sessionIdManager.putListener(param1.getId(), param1.getSessionData());
                    param1.doInvalidate();
                }
            }
        }
        if (v2 == null) return;
        v2.close();
    }

    @Override
    public void putSession(String param1, Session param2) throws Exception {
        ReentrantLockGuard.LockHandle v3;
        block13: {
            block12: {
                if (param1 == null || param2 == null) {
                    throw new IllegalArgumentException("Put key=" + param1 + " session=" + (param2 == null ? "null" : param2.getId()));
                }
                v3 = param2.getLock();
                {
                    block16: {
                        block15: {
                            block14: {
                                if (param2.getSessionHandler() == null) {
                                    throw new IllegalStateException("Session " + param1 + " is not managed");
                                }
                                if (param2.isInvalid()) break block12;
                                param2.invalidateSession();
                                if (param2.getCreated() > 0L) break block14;
                                param2.setDirty(false);
                                if (this.sessionIdManager.isSessionSerializationEnabled()) break block15;
                                this.sessionIdManager.putListener(param1, param2.getSessionData());
                                if (this.getMaxCookieAge() == 0) {
                                    if (sessionContext.isDebugEnabled()) {
                                        sessionContext.debug("Eviction on request exit id={}", param1);
                                    }
                                    this.deleteSessionData(param2.getId());
                                    param2.setNew(false);
                                    break block13;
                                }
                                break block16;
                            }
                            if (sessionContext.isDebugEnabled()) {
                                sessionContext.debug("Req count={} for id={}", param2.getCreated(), param1);
                            }
                            param2.setNew(true);
                            this.storeSessionData(param1, param2);
                            break block13;
                        }
                        param2.notifyActivationListeners();
                        if (sessionContext.isDebugEnabled()) {
                            sessionContext.debug("Session passivating id={}", param1);
                        }
                        this.sessionIdManager.putListener(param1, param2.getSessionData());
                        if (this.getMaxCookieAge() == 0) {
                            this.deleteSessionData(param1);
                            param2.setNew(false);
                            if (!sessionContext.isDebugEnabled()) break block13;
                        } else {
                            param2.doInvalidate();
                            param2.setNew(true);
                            this.storeSessionData(param1, param2);
                            if (sessionContext.isDebugEnabled()) {
                                sessionContext.debug("Session reactivated id={}", param1);
                            }
                            break block13;
                        }
                        sessionContext.debug("Evicted on request exit id={}", param1);
                        break block13;
                    }
                    param2.setNew(true);
                    this.storeSessionData(param1, param2);
                    if (sessionContext.isDebugEnabled()) {
                        sessionContext.debug("Non passivating SessionDataStore, session in SessionCache only id={}", param1);
                    }
                    break block13;
                }
            }
            if (v3 == null) return;
            v3.close();
            return;
        }
        if (v3 == null) return;
        v3.close();
    }

    @Override
    public boolean isSessionIdValid(String param1) throws Exception {
        Session v2 = this.getSessionById(param1);
        if (v2 == null) return this.sessionIdManager.containsSession(param1);
        ReentrantLockGuard.LockHandle v3 = v2.getLock();
        try {
            return v2.isIdle();
        }
        finally {
            if (v3 != null) v3.close();
        }
    }

    @Override
    public Session getSessionFromCache(String param1) throws Exception {
        Session v2 = this.checkSession(param1, false);
        if (this.sessionIdManager != null) {
            boolean v3 = this.sessionIdManager.hasListener(param1);
            if (sessionContext.isDebugEnabled()) {
                sessionContext.debug("Session {} deleted in session data store {}", param1, v3);
            }
        }
        if (v2 == null) {
            return this.deleteSessionData(param1);
        }
        v2.setNew(false);
        return this.deleteSessionData(param1);
    }

    @Override
    public Set<String> evictIdleSessions(Set<String> param1) {
        String v5;
        if (!this.isStarted()) {
            return Collections.emptySet();
        }
        if (sessionContext.isDebugEnabled()) {
            sessionContext.debug("{} checking expiration on {}", this, param1);
        }
        Set<String> v2 = this.sessionIdManager.filterCandidates(param1);
        HashSet<Object> v3 = new HashSet<Object>();
        if (v2 == null) return v2;
        Iterator<String> v4 = v2.iterator();
        while (v4.hasNext()) {
            v5 = v4.next();
            Session v6 = this.getSessionById((String)v5);
            if (v6 == null || v6.getCreated() <= 0L) continue;
            v3.add(v5);
        }
        try {
            v2.removeAll(v3);
            return v2;
        }
        catch (UnsupportedOperationException unsupportedOperationException) {
            Set<String> v7 = new HashSet<String>(v2);
            v7.removeAll(v3);
            return v7;
        }
    }

    @Override
    public void evictSession(Session param1) {
        ReentrantLockGuard.LockHandle v2;
        block12: {
            block13: {
                if (param1 == null) {
                    return;
                }
                if (sessionContext.isDebugEnabled()) {
                    sessionContext.debug("Checking for idle {}", param1.getId());
                }
                v2 = param1.getLock();
                try {
                    if (this.getMaxCookieAge() <= 0 || !param1.expire(this.getMaxCookieAge())) break block12;
                    break block13;
                }
                finally {
            if (v2 != null) v2.close();
        }
            }
            if (param1.isIdle() && param1.isRenewed() && param1.getCreated() <= 0L) {
                try {
                    if (sessionContext.isDebugEnabled()) {
                        sessionContext.debug("Evicting idle session {}", param1.getId());
                    }
                    if (this.isCheckRemoteSessionEncoding() && this.sessionIdManager != null) {
                        if (this.sessionIdManager.isSessionSerializationEnabled()) {
                            param1.notifyActivationListeners();
                        }
                        param1.getSessionData().setDirty(true);
                        this.sessionIdManager.putListener(param1.getId(), param1.getSessionData());
                    }
                    this.deleteSessionData(param1.getId());
                    param1.setNew(false);
                    break block12;
                }
                catch (Exception v3) {
                sessionContext.debug2("Passivation of idle session {} failed", param1.getId());
                sessionContext.debug(v3);
            }
            }
        }
        if (v2 == null) return;
        v2.close();
    }

    @Override
    public Session newSessionWithTimestamps(String param1, String param2, String param3, String param4) throws Exception {
        if (StringCache.isAscii(param1)) {
            throw new IllegalArgumentException("Old session id is null");
        }
        if (!StringCache.isAscii(param2)) {
            Session v5 = this.checkSession(param1, true);
            this.commitSession(v5, param2, param4);
            return v5;
        }
        throw new IllegalArgumentException("New session id is null");
    }

    public void commitSession(Session param1, String param2, String param3) throws Exception {
        if (param1 == null) {
            return;
        }
        String v52 = param1.getId();
        ReentrantLockGuard.LockHandle v4 = param1.getLock();
        try {
            param1.checkValidForWrite();
            param1.getSessionData().setId(param2);
            param1.getSessionData().setCreated(0L);
            param1.getSessionData().setDirty(true);
            param1.setLastNode(param3);
            param1.setDirty(true);
            this.storeSessionData(param2, param1);
            this.deleteSessionData(v52);
            if (this.sessionIdManager != null) {
                this.sessionIdManager.containsSession(v52);
                this.sessionIdManager.putListener(param2, param1.getSessionData());
            }
            if (sessionContext.isDebugEnabled()) {
                sessionContext.debug("Session id {} swapped for new id {}", v52, param2);
            }
        }
        catch (Exception v52e) {
            sessionContext.debug2("Unable to swap session id", v52e);
        }
        finally {
            if (v4 != null) v4.close();
        }
    }

    public boolean isUsingCookies() {
        return this.saveOnCreate;
    }

    @ManagedAttribute(value="save sessions before evicting from cache", readonly=true)
    public boolean isCheckRemoteSessionEncoding() {
        return this.secureRequestOnly;
    }

    @Override
    public Session newSessionFromRequest(HttpServletRequest param1, String param2, long param3, long param5) {
        if (sessionContext.isDebugEnabled()) {
            sessionContext.debug("Creating new session id=" + param2, new Object[0]);
        }
        Session v7 = this.newSessionDataWithRequest(param1, this.sessionIdManager.newSessionData(param2, param3, param3, param3, param5));
        v7.getSessionData().setLastNode(this.sessionCache.getHostName());
        try {
            if (!this.isHttpOnly()) return v7;
            if (this.sessionIdManager == null) return v7;
            this.sessionIdManager.putListener(param2, v7.getSessionData());
            return v7;
        }
        catch (Exception v8) {
            sessionContext.debug2("Save of new session {} failed", param2);
            sessionContext.debug(v8);
            return v7;
        }
    }

    @Override
    public String toString() {
        return String.format("%s@%x[evict=%d,removeUnloadable=%b,saveOnCreate=%b,saveOnInactiveEvict=%b]", this.getClass().getName(), this.hashCode(), this.maxCookieAge, this.usingCookies, this.httpOnly, this.secureRequestOnly);
    }
}

