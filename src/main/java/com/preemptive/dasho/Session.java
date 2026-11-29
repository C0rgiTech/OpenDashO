package com.preemptive.dasho;

import com.preemptive.dasho.AdaptiveExecutionStrategy;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ReentrantLockGuard;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.SessionData;
import com.preemptive.dasho.SessionHandler;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSessionActivationListener;
import javax.servlet.http.HttpSessionBindingEvent;
import javax.servlet.http.HttpSessionBindingListener;
import javax.servlet.http.HttpSessionContext;
import javax.servlet.http.HttpSessionEvent;

public class Session
implements SessionHandler.ManagedSession {
    private static final Logger LOG = ResourceLoader.getNamedLogger("org.eclipse.jetty.server.session");
    public final SessionData sessionData;
    public final SessionHandler sessionHandler;
    public String lastNode;
    public long created;
    public boolean accessed;
    public boolean newSession;
    public State5 state = State5.VALID;
    public ReentrantLockGuard locker = new ReentrantLockGuard();
    public Condition stateLock = this.locker.newCondition();
    public boolean dirty = false;
    public final IdleTimer idleTimer;

    public Session(SessionHandler param1, HttpServletRequest param2, SessionData param3) {
        this.sessionHandler = param1;
        this.sessionData = param3;
        this.newSession = true;
        this.sessionData.setDirty(true);
        this.idleTimer = new IdleTimer();
    }

    public Session(SessionHandler param1, SessionData param2) {
        this.sessionHandler = param1;
        this.sessionData = param2;
        this.idleTimer = new IdleTimer();
    }

    public long getCreated() {
        long v2;
        ReentrantLockGuard.LockHandle v1 = this.locker.acquire();
        try {
            v2 = this.created;
        }
        catch (Throwable v4) {
            if (v1 == null) throw v4;
            try {
                v1.close();
                throw v4;
            }
            catch (Throwable v5) {
                v4.addSuppressed(v5);
                throw v4;
            }
        }
        if (v1 == null) return v2;
        v1.close();
        return v2;
    }

    public void setLastNode(String param1) {
        this.lastNode = param1;
    }

    public void clearSession() {
        ReentrantLockGuard.LockHandle v1 = this.locker.acquire();
        try {
            SessionData sessionData = this.sessionData;
            sessionData.setMaxInactiveInterval(sessionData.getLastSaved());
        }
        finally {
            if (v1 != null) {
                v1.close();
            }
        }
    }

    public void bumpAccessed() {
        ReentrantLockGuard.LockHandle v1 = this.locker.acquire();
        try {
            ++this.created;
            if (LOG.isDebugEnabled()) {
                LOG.debug("Session {} in use, stopping timer, active requests={}", this.getId(), this.created);
            }
            this.idleTimer.cancel();
        } finally {
            if (v1 != null) {
                v1.close();
            }
        }
    }

    public boolean access(long param1) {
        ReentrantLockGuard.LockHandle v3 = this.locker.acquire();
        try {
            if (!this.isIdle() || !this.isRenewed()) {
                return false;
            }
            this.newSession = false;
            long v5 = this.sessionData.getLastSaved();
            this.sessionData.setLastSaved(param1);
            this.sessionData.setInactivityTimeout(v5);
            this.sessionData.setExpiry(param1);
            if (!this.renewExpiry(param1)) {
                return true;
            }
            this.invalidate();
            return false;
        }
        finally {
            if (v3 != null) {
                v3.close();
            }
        }
    }

    public void invalidateSession() {
        ReentrantLockGuard.LockHandle v1 = this.locker.acquire();
        try {
            --this.created;
            if (LOG.isDebugEnabled()) {
                LOG.debug("Session {} complete, active requests={}", this.getId(), this.created);
            }
            if (this.created != 0L) {
                return;
            }
            long v2 = System.currentTimeMillis();
            this.sessionData.setExpiry(v2);
            this.idleTimer.setTimeout(this.computeExpiry(v2));
        }
        finally {
            if (v1 != null) {
                v1.close();
            }
        }
    }

    public boolean renewExpiry(long param1) {
        ReentrantLockGuard.LockHandle v3 = this.locker.acquire();
        try {
            return this.sessionData.isExpiredAt(param1);
        } finally {
            if (v3 != null) {
                v3.close();
            }
        }
    }

    public boolean expire(int param1) {
        long v2 = System.currentTimeMillis();
        ReentrantLockGuard.LockHandle v4 = this.locker.acquire();
        boolean v5;
        try {
            v5 = this.sessionData.getLastSaved() + (long)param1 * 1000L <= v2;
        } finally {
            if (v4 != null) {
                v4.close();
            }
        }
        return v5;
    }

    public void setAttributeInternal(String param1, Object param2, Object param3) {
        if (param2 != null) {
            if (param2.equals(param3)) return;
        }
        if (param3 != null) {
            this.unbindValue(param1, param3);
        }
        if (param2 != null) {
            this.bindValue(param1, param2);
        }
        if (this.sessionHandler != null) {
            this.sessionHandler.notifyAttributeChanged(this, param1, param3, param2);
            return;
        }
        throw new IllegalStateException("No session manager for session " + this.sessionData.getId());
    }

    public void unbindValue(String param1, Object param2) {
        if (param2 != null && param2 instanceof HttpSessionBindingListener) {
            ((HttpSessionBindingListener)param2).valueUnbound(new HttpSessionBindingEvent(this, param1));
        }
    }

    public void bindValue(String param1, Object param2) {
        if (param2 != null && param2 instanceof HttpSessionBindingListener) {
            ((HttpSessionBindingListener)param2).valueBound(new HttpSessionBindingEvent(this, param1));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Unable to fully structure code
     */
    public void doInvalidate() {
        boolean v1 = this.getSessionData().isDirty();
        try {
            HttpSessionEvent v2 = new HttpSessionEvent(this);
            Iterator<String> v3 = this.sessionData.getKeys().iterator();
            while (v3.hasNext()) {
                var v4 = this.sessionData.getAttribute((String)v3.next());
                if (v4 instanceof HttpSessionActivationListener) {
                    HttpSessionActivationListener v5 = (HttpSessionActivationListener)v4;
                    v5.sessionDidActivate(v2);
                }
            }
        } finally {
            this.getSessionData().setDirty(v1);
        }
    }

    public void notifyActivationListeners() {
        HttpSessionEvent v1 = new HttpSessionEvent(this);
        Iterator<String> v2 = this.sessionData.getKeys().iterator();
        while (v2.hasNext()) {
            var v3 = this.sessionData.getAttribute(v2.next());
            if (!(v3 instanceof HttpSessionActivationListener)) continue;
            HttpSessionActivationListener v4 = (HttpSessionActivationListener)v3;
            v4.sessionWillPassivate(v1);
        }
    }

    public boolean isIdle() {
        boolean bl;
        ReentrantLockGuard.LockHandle v1 = this.locker.acquire();
        try {
            bl = this.state == State5.VALID;
        }
        catch (Throwable v22) {
            if (v1 != null) {
                try {
                    v1.close();
                }
                catch (Throwable v3) {
                    v22.addSuppressed(v3);
                }
            }
            throw v22;
        }
        if (v1 != null) {
            v1.close();
        }
        return bl;
    }

    public boolean isInvalid() {
        ReentrantLockGuard.LockHandle v1 = this.locker.acquire();
        try {
            return this.state == State5.INVALID || this.state == State5.INVALIDATING;
        } finally {
            if (v1 != null) {
                v1.close();
            }
        }
    }

    public long getAccessed() {
        long v2;
        ReentrantLockGuard.LockHandle v1 = this.locker.acquire();
        try {
            v2 = this.sessionData.getMaxInactiveInterval();
        }
        catch (Throwable v4) {
            if (v1 == null) throw v4;
            try {
                v1.close();
                throw v4;
            }
            catch (Throwable v5) {
                v4.addSuppressed(v5);
                throw v4;
            }
        }
        if (v1 == null) return v2;
        v1.close();
        return v2;
    }

    @Override
    public long getCreationTime() throws IllegalStateException {
        ReentrantLockGuard.LockHandle v1 = this.locker.acquire();
        try {
            this.checkValidForRead();
            return this.sessionData.getExpiry();
        }
        finally {
            if (v1 != null) {
                v1.close();
            }
        }
    }

    @Override
    public String getId() {
        ReentrantLockGuard.LockHandle v1 = this.locker.acquire();
        try {
            return this.sessionData.getId();
        } finally {
            if (v1 != null) {
                v1.close();
            }
        }
    }

    public String getLastNode() {
        return this.lastNode;
    }

    @Override
    public long getLastAccessedTime() {
        ReentrantLockGuard.LockHandle v1 = this.locker.acquire();
        try {
            this.checkValidForRead();
            return this.sessionData.getInactivityTimeout();
        }
        finally {
            if (v1 != null) {
                v1.close();
            }
        }
    }

    @Override
    public ServletContext getServletContext() {
        if (this.sessionHandler == null) {
            throw new IllegalStateException("No session manager for session " + this.sessionData.getId());
        }
        return this.sessionHandler.sessionTracker;
    }

    @Override
    public void setMaxInactiveInterval(int param1) {
        ReentrantLockGuard.LockHandle v2 = this.locker.acquire();
        try {
            this.sessionData.setCookieSet((long)param1 * 1000L);
            this.sessionData.clear();
            this.sessionData.setDirty(true);
            if (!LOG.isDebugEnabled()) {
            }
            if (param1 <= 0) {
                LOG.debug("Session {} is now immortal (maxInactiveInterval={})", this.sessionData.getId(), param1);
            }
            LOG.debug("Session {} maxInactiveInterval={}", this.sessionData.getId(), param1);
        }
        finally {
            if (v2 == null) return;
        }
        v2.close();
    }

    public long computeExpiry(long param1) {
        long v3 = 0L;
        ReentrantLockGuard.LockHandle v5 = this.locker.acquire();
        try {
            block15: {
                block16: {
                    long l;
                    block12: {
                        int v10;
                        long v8;
                        long v6;
                        block14: {
                            block17: {
                                block9: {
                                    block13: {
                                        block11: {
                                            block8: {
                                                v6 = this.sessionData.getAccessed() - param1;
                                                v8 = this.sessionData.getCookieSet();
                                                v10 = this.getSessionHandler().getSessionCache().getMaxCookieAge();
                                                if (v8 > 0L) break block8;
                                                break block9;
                                            }
                                            if (v10 != -1) break block11;
                                            if (v6 <= 0L) break block12;
                                            break block13;
                                        }
                                        if (v10 != 0) break block14;
                                        v3 = -1L;
                                        if (LOG.isDebugEnabled()) {
                                            LOG.debug("Session {} evict on exit", this.getId());
                                        }
                                        break block15;
                                    }
                                    l = v6;
                                    break block16;
                                }
                                if (v10 >= 1) break block17;
                                v3 = -1L;
                                if (!LOG.isDebugEnabled()) break block15;
                                LOG.debug("Session {} is immortal && no inactivity eviction", this.getId());
                                break block15;
                            }
                            v3 = TimeUnit.SECONDS.toMillis(v10);
                            if (LOG.isDebugEnabled()) {
                                LOG.debug("Session {} is immortal; evict after {} sec inactivity", this.getId(), v10);
                            }
                            break block15;
                        }
                        v3 = v6 > 0L ? Math.min(v8, TimeUnit.SECONDS.toMillis(v10)) : 0L;
                        if (LOG.isDebugEnabled()) {
                            LOG.debug("Session {} timer set to lesser of maxInactive={} and inactivityEvict={}", this.getId(), v8, v10);
                        }
                        break block15;
                    }
                    l = v3 = 0L;
                }
                if (LOG.isDebugEnabled()) {
                    LOG.debug("Session {} no eviction", this.getId());
                }
            }
            return v3;
        }
        finally {
            if (v5 != null) {
                v5.close();
            }
        }
    }

    @Override
    public int getMaxInactiveInterval() {
        ReentrantLockGuard.LockHandle v1 = this.locker.acquire();
        try {
            long v2 = this.sessionData.getCookieSet();
            long l = v2 < 0L ? -1L : v2 / 1000L;
            return (int)l;
        } finally {
            if (v1 != null) {
                v1.close();
            }
        }
    }

    @Override
    @Deprecated
    public HttpSessionContext getSessionContext() {
        this.checkValidForRead();
        return SessionHandler.sessionContext;
    }

    public SessionHandler getSessionHandler() {
        return this.sessionHandler;
    }

    public void checkValidForWrite() throws IllegalStateException {
        this.checkValid();
        if (this.state == State5.INVALID) {
            throw new IllegalStateException("Not valid for write: id=" + this.sessionData.getId() + " created=" + this.sessionData.getExpiry() + " accessed=" + this.sessionData.getLastSaved() + " lastaccessed=" + this.sessionData.getInactivityTimeout() + " maxInactiveMs=" + this.sessionData.getCookieSet() + " expiry=" + this.sessionData.getAccessed());
        }
        if (this.state == State5.INVALIDATING) {
            return;
        }
        if (this.isRenewed()) {
            return;
        }
        throw new IllegalStateException("Not valid for write: id=" + this.sessionData.getId() + " not resident");
    }

    public void checkValidForRead() throws IllegalStateException {
        this.checkValid();
        if (this.state == State5.INVALID) {
            throw new IllegalStateException("Invalid for read: id=" + this.sessionData.getId() + " created=" + this.sessionData.getExpiry() + " accessed=" + this.sessionData.getLastSaved() + " lastaccessed=" + this.sessionData.getInactivityTimeout() + " maxInactiveMs=" + this.sessionData.getCookieSet() + " expiry=" + this.sessionData.getAccessed());
        }
        if (this.state == State5.INVALIDATING) {
            return;
        }
        if (this.isRenewed()) {
            return;
        }
        throw new IllegalStateException("Invalid for read: id=" + this.sessionData.getId() + " not resident");
    }

    public void checkValid() throws IllegalStateException {
        if (!this.locker.isLocked()) {
            throw new IllegalStateException("Session not locked");
        }
    }

    @Override
    public Object getAttribute(String param1) {
        ReentrantLockGuard.LockHandle v2 = this.locker.acquire();
        try {
            this.checkValidForRead();
            return this.sessionData.getAttribute(param1);
        } finally {
            if (v2 != null) {
                v2.close();
            }
        }
    }

    @Override
    @Deprecated
    public Object getValue(String param1) {
        ReentrantLockGuard.LockHandle v2 = this.locker.acquire();
        try {
            this.checkValidForRead();
            return this.sessionData.getAttribute(param1);
        }
        finally {
            if (v2 != null) {
                v2.close();
            }
        }
    }

    @Override
    public Enumeration<String> getAttributeNames() {
        ReentrantLockGuard.LockHandle v1 = this.locker.acquire();
        try {
            this.checkValidForRead();
            final Iterator<String> v2 = this.sessionData.getKeys().iterator();
            return new Enumeration<String>(){

                @Override
                public boolean hasMoreElements() {
                    return v2.hasNext();
                }

                @Override
                public String nextElement() {
                    return (String)v2.next();
                }
            };
        } finally {
            if (v1 != null) {
                v1.close();
            }
        }
    }

    @Override
    @Deprecated
    public String[] getValueNames() throws IllegalStateException {
        ReentrantLockGuard.LockHandle v1 = this.locker.acquire();
        try {
            this.checkValidForRead();
            ArrayList<String> v3 = new ArrayList<String>();
            Iterator<String> v2 = this.sessionData.getKeys().iterator();
            while (v2.hasNext()) {
                v3.add(v2.next());
            }
            return v3.toArray(new String[v3.size()]);
        } finally {
            if (v1 != null) {
                v1.close();
            }
        }
    }

    @Override
    public void setAttribute(String param1, Object param2) {
        Object v3 = null;
        ReentrantLockGuard.LockHandle v4 = this.locker.acquire();
        try {
            this.checkValidForWrite();
            v3 = this.sessionData.setAttribute(param1, param2);
        } finally {
            if (v4 != null) {
                v4.close();
            }
        }
        if (param2 != null || v3 != null) {
            this.setAttributeInternal(param1, param2, v3);
        }
    }

    @Override
    @Deprecated
    public void putValue(String param1, Object param2) {
        this.setAttribute(param1, param2);
    }

    @Override
    public void removeAttribute(String param1) {
        this.setAttribute(param1, null);
    }

    @Override
    @Deprecated
    public void removeValue(String param1) {
        this.setAttribute(param1, null);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public void accessRequest(HttpServletRequest param1) {
      if (this.sessionHandler == null) {
         throw new IllegalStateException("No session manager for session " + this.sessionData.getId());
      } else {
         var v4 = this.locker.acquire();

         String v2;
         String v3 = null;
         try {
            label106:
            while (true) {
               switch (this.state) {
                  case INVALID:
                  case INVALIDATING:
                     throw new IllegalStateException();
                  case CHANGING:
                     try {
                        this.stateLock.await();
                        break;
                     } catch (InterruptedException var10) {
                        throw new RuntimeException(var10);
                     }
                  case VALID:
                     this.state = Session.State5.CHANGING;
                     v2 = this.sessionData.getId();
                     v3 = this.getLastNode();
                     break label106;
                  default:
                     throw new IllegalStateException();
               }
            }
         } catch (Throwable var12) {
            if (v4 != null) {
               try {
                  v4.close();
               } catch (Throwable var8) {
                  var12.addSuppressed(var8);
               }
            }

            throw var12;
         }

         if (v4 != null) {
            v4.close();
         }

         var var13 = this.sessionHandler.scheduler.renewCompositeSessionId(v2, v3, param1);
         var v5 = this.locker.acquire();

         try {
            switch (this.state) {
               case INVALID:
               case INVALIDATING:
                  throw new IllegalStateException("Session invalid");
               case CHANGING:
                  if (v2.equals(var13)) {
                     throw new IllegalStateException("Unable to change session id");
                  }

                  this.sessionData.setId(var13);
                  this.setLastNode(this.sessionHandler.scheduler.renewSessionId(var13, param1));
                  this.setDirty(true);
                  this.state = Session.State5.VALID;
                  this.stateLock.signalAll();
                  break;
               default:
                  throw new IllegalStateException();
            }
         } catch (Throwable var11) {
            if (v5 != null) {
               try {
                  v5.close();
               } catch (Throwable var9) {
                  var11.addSuppressed(var9);
               }
            }

            throw var11;
         }

         if (v5 != null) {
            v5.close();
         }
      }
   }

    @Override
    public void invalidate() {
        block6: {
            if (this.sessionHandler == null) {
                throw new IllegalStateException("No session manager for session " + this.sessionData.getId());
            }
            boolean v1 = this.isNew2();
            try {
                if (!v1) return;
            }
            catch (Exception v2) {
                LOG.debug(v2);
                return;
            }
            {
                try {
                    this.sessionHandler.notifySessionDestroyed(this);
                    break block6;
                }
                catch (Exception v2) {
                    LOG.warnWithError("Error during Session destroy listener", v2);
                }
            }
            this.markInvalid();
            this.sessionHandler.getScheduler().removeInvalidSessionId(this.sessionData.getId());
            return;
        }
        this.markInvalid();
        this.sessionHandler.getScheduler().removeInvalidSessionId(this.sessionData.getId());
    }

    public ReentrantLockGuard.LockHandle getLock() {
        return this.locker.acquire();
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public boolean isNew2() {
        boolean v1 = false;
        ReentrantLockGuard.LockHandle v2 = this.locker.acquire();
        try {
            while (true) {
                switch (this.state) {
                    case INVALID:
                        throw new IllegalStateException();
                    case INVALIDATING:
                        if (LOG.isDebugEnabled()) {
                            LOG.debug("Session {} already being invalidated", this.sessionData.getId());
                        }
                        return v1;
                    case CHANGING:
                        try {
                            if (LOG.isDebugEnabled()) {
                                LOG.debug("Session {} waiting for id change to complete", this.sessionData.getId());
                            }
                            this.stateLock.await();
                        } catch (InterruptedException var6) {
                            throw new RuntimeException(var6);
                        }
                        continue;
                    case VALID:
                        v1 = true;
                        this.state = State5.INVALIDATING;
                        return v1;
                    default:
                        throw new IllegalStateException();
                }
            }
        } finally {
            if (v2 != null) {
                v2.close();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void markInvalid() throws IllegalStateException {
        ReentrantLockGuard.LockHandle v1 = this.locker.acquire();
        try {
            if (LOG.isDebugEnabled()) {
                LOG.debug("invalidate {}", this.sessionData.getId());
            }
            if (this.state == State5.VALID || this.state == State5.INVALIDATING) {
                for (String v4 : new java.util.ArrayList<String>(this.sessionData.getKeys())) {
                    var v5 = this.sessionData.setAttribute(v4, null);
                    if (v5 != null) {
                        this.setAttributeInternal(v4, null, v5);
                    }
                }
            }
        } finally {
            this.state = State5.INVALID;
            this.sessionHandler.addSession(this);
            this.stateLock.signalAll();
            if (v1 != null) {
                v1.close();
            }
        }
    }

    @Override
    public boolean isNew() throws IllegalStateException {
        ReentrantLockGuard.LockHandle v1 = this.locker.acquire();
        try {
            this.checkValidForRead();
            return this.newSession;
        } finally {
            if (v1 != null) {
                v1.close();
            }
        }
    }

    public void setDirty(boolean param1) {
        ReentrantLockGuard.LockHandle v2 = this.locker.acquire();
        try {
            this.accessed = param1;
        } finally {
            if (v2 != null) {
                v2.close();
            }
        }
    }

    public boolean isValid() {
        ReentrantLockGuard.LockHandle v1 = this.locker.acquire();
        try {
            return this.accessed;
        } finally {
            if (v1 != null) {
                v1.close();
            }
        }
    }

    @Override
    public Session getSession() {
        return this;
    }

    public SessionData getSessionData() {
        return this.sessionData;
    }

    public void setNew(boolean param1) {
        this.dirty = param1;
        if (!this.dirty) {
            this.idleTimer.start();
        }
    }

    public boolean isRenewed() {
        return this.dirty;
    }

    public String toString() {
        ReentrantLockGuard.LockHandle v1 = this.locker.acquire();
        try {
            return String.format("%s@%x{id=%s,x=%s,req=%d,res=%b}", this.getClass().getSimpleName(), this.hashCode(), this.sessionData.getId(), this.lastNode, this.created, this.dirty);
        } finally {
            if (v1 != null) {
                v1.close();
            }
        }
    }

    public class IdleTimer {
        public final AdaptiveExecutionStrategy timer;

        public IdleTimer() {
            this.timer = new AdaptiveExecutionStrategy(Session.this.getSessionHandler().getSessionStats()){

                @Override
                public void expired() {
                    if (LOG.isDebugEnabled()) {
                        LOG.debug("Timer expired for session {}", Session.this.getId());
                    }
                    long v1 = System.currentTimeMillis();
                    Session.this.getSessionHandler().scheduleSessionTimeout(Session.this, v1);
                    ReentrantLockGuard.LockHandle v3 = Session.this.getLock();
                    try {
                        if (Session.this.isRenewed() && Session.this.getCreated() <= 0L && Session.this.isIdle() && !Session.this.renewExpiry(v1)) {
                            IdleTimer.this.setTimeout(Session.this.computeExpiry(v1));
                        }
                    } finally {
                        if (v3 != null) {
                            v3.close();
                        }
                    }
                }
            };
        }

        public void setTimeout(long param1) {
            if (param1 < 0L) {
                if (!LOG.isDebugEnabled()) return;
                LOG.debug("Not starting timer for session {}", Session.this.getId());
                return;
            }
            if (LOG.isDebugEnabled()) {
                LOG.debug("(Re)starting timer for session {} at {}ms", Session.this.getId(), param1);
            }
            this.timer.tryProduce(param1, TimeUnit.MILLISECONDS);
        }

        public void cancel() {
            this.timer.isIdle();
            if (LOG.isDebugEnabled()) {
                LOG.debug("Cancelled timer for session {}", Session.this.getId());
            }
        }

        public void start() {
            this.timer.destroy();
            if (LOG.isDebugEnabled()) {
                LOG.debug("Destroyed timer for session {}", Session.this.getId());
            }
        }
    }

    public static enum State5 {
        VALID,
        INVALID,
        INVALIDATING,
        CHANGING;

    }
}

