package com.preemptive.dasho;

import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.Cookie;
import com.preemptive.dasho.DurationStatistics;
import com.preemptive.dasho.HttpException;
import com.preemptive.dasho.JettyHttpServer;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MemorySessionDataStore;
import com.preemptive.dasho.NetworkAddress;
import com.preemptive.dasho.NullSessionCache;
import com.preemptive.dasho.ProcessingException;
import com.preemptive.dasho.ReentrantLockGuard;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.RequestCounters;
import com.preemptive.dasho.RequestScopeContext;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ScheduledExecutorScheduler2;
import com.preemptive.dasho.ScheduledTaskExecutor;
import com.preemptive.dasho.Session;
import com.preemptive.dasho.SessionCache;
import com.preemptive.dasho.SessionCacheFactory;
import com.preemptive.dasho.SessionDataStoreFactory;
import com.preemptive.dasho.SessionIdManager;
import com.preemptive.dasho.SessionIdManager2;
import com.preemptive.dasho.SessionStore;
import com.preemptive.dasho.StringCache;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Enumeration;
import java.util.EventListener;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.servlet.DispatcherType;
import javax.servlet.ServletException;
import javax.servlet.SessionCookieConfig;
import javax.servlet.SessionTrackingMode;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSessionAttributeListener;
import javax.servlet.http.HttpSessionBindingEvent;
import javax.servlet.http.HttpSessionContext;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionIdListener;
import javax.servlet.http.HttpSessionListener;
import org.eclipse.jetty.http.Syntax;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;

@ManagedObject
public class SessionHandler
extends RequestScopeContext {
    public static final Logger sessionIdManager = ResourceLoader.getNamedLogger("org.eclipse.jetty.server.session");
    public static final EnumSet<SessionTrackingMode> trackingModes = EnumSet.of(SessionTrackingMode.COOKIE, SessionTrackingMode.URL);
    public static final String sessionPathParameter = null;
    public static final Set<SessionTrackingMode> eventListeners = Collections.unmodifiableSet(new HashSet<SessionTrackingMode>(Arrays.asList(SessionTrackingMode.COOKIE, SessionTrackingMode.URL)));
    public static final Class<? extends EventListener>[] sessionListenerClasses = new Class[]{HttpSessionAttributeListener.class, HttpSessionIdListener.class, HttpSessionListener.class};
    public static final BigDecimal maxCookieAgeSeconds = new BigDecimal(0x2222222);
    public static final HttpSessionContext sessionContext = new HttpSessionContext(){

        @Override
        public HttpSession getSession(String param1) {
            return null;
        }

        public Enumeration getIds() {
            return Collections.enumeration(Collections.EMPTY_LIST);
        }
    };
    public int maxInactiveInterval = -1;
    public boolean checkRemoteSessionEncoding = false;
    public SessionIdManager scheduler;
    public boolean secureRequestOnly = false;
    public boolean httpOnlyCookies = true;
    public final List<HttpSessionAttributeListener> attributeListeners = new CopyOnWriteArrayList<HttpSessionAttributeListener>();
    public final List<HttpSessionListener> sessionListeners = new CopyOnWriteArrayList<HttpSessionListener>();
    public final List<HttpSessionIdListener> sessionIdListeners = new CopyOnWriteArrayList<HttpSessionIdListener>();
    public ClassLoader classLoader;
    public ContextHandler.Context sessionTracker;
    public NetworkAddress executor;
    public String cookieName = "JSESSIONID";
    public String cookieDomain = "jsessionid";
    public String cookiePath = ";" + this.cookieDomain + "=";
    public String cookieComment;
    public String cookieConfigName;
    public int cookieMaxAge = -1;
    public int refreshRate;
    public boolean renewSessionId;
    public String cookieValuePrefix;
    public SessionCache sessionCache;
    public final DurationStatistics sessionStoreConfig = new DurationStatistics();
    public final RequestCounters serverConfig = new RequestCounters();
    public Set<SessionTrackingMode> virtualHosts;
    public boolean lazyLoad;
    public boolean persistSessions = true;
    public Set<String> defaultSessionIds = ConcurrentHashMap.newKeySet();
    public ScheduledTaskExecutor sessionStats;
    public boolean initialized = false;
    private SessionCookieConfig cookieConfig = new SessionCookieConfigImpl();

    public SessionHandler() {
        this.setTrackingModes(eventListeners);
    }

    public Cookie getManagedSession(HttpSession param1, boolean param2) {
        long v3 = System.currentTimeMillis();
        Session v5 = ((ManagedSession)param1).getSession();
        if (!(v5.access(v3) && this.isRenewSessionId() && (v5.isValid() || this.getSessionCookieConfig().getMaxAge() > 0 && this.getMaxInactiveInterval() > 0 && (v3 - v5.getAccessed()) / 1000L > (long)this.getMaxInactiveInterval()))) {
            return null;
        }
        Cookie v6 = this.changeSessionId(param1, this.sessionTracker == null ? "/" : this.sessionTracker.getContextPath(), param2);
        v5.clearSession();
        v5.setDirty(false);
        return v6;
    }

    public void addEventListener(EventListener param1) {
        if (param1 instanceof HttpSessionAttributeListener) {
            this.attributeListeners.add((HttpSessionAttributeListener)param1);
        }
        if (param1 instanceof HttpSessionListener) {
            this.sessionListeners.add((HttpSessionListener)param1);
        }
        if (param1 instanceof HttpSessionIdListener) {
            this.sessionIdListeners.add((HttpSessionIdListener)param1);
        }
        this.addBean(param1, false);
    }

    public void notifySessionDestroyed(final Session param1) {
        if (param1 == null) {
            return;
        }
        if (this.sessionListeners != null) {
            Runnable v2 = new Runnable(){

                public void run() {
                    HttpSessionEvent v1 = new HttpSessionEvent(param1);
                    for (int v2 = SessionHandler.this.sessionListeners.size() - 1; v2 >= 0; v2 += -1) {
                        SessionHandler.this.sessionListeners.get(v2).sessionDestroyed(v1);
                    }
                }
            };
            this.executor.runInContext(v2);
        }
    }

    public void notifySessionCreated(Session param1) {
        if (param1 == null) {
            return;
        }
        if (this.sessionListeners != null) {
            HttpSessionEvent v2 = new HttpSessionEvent(param1);
            for (int v3 = this.sessionListeners.size() - 1; v3 >= 0; v3 += -1) {
                this.sessionListeners.get(v3).sessionCreated(v2);
            }
        }
    }

    public void notifySessionIdChanged(Session param1, String param2) {
        if (this.sessionIdListeners.isEmpty()) return;
        HttpSessionEvent v3 = new HttpSessionEvent(param1);
        Iterator<HttpSessionIdListener> v4 = this.sessionIdListeners.iterator();
        while (v4.hasNext()) {
            HttpSessionIdListener v5 = v4.next();
            v5.sessionIdChanged(v3, param2);
        }
        return;
    }

    public void completeSession(HttpSession param1) {
        if (sessionIdManager.isDebugEnabled()) {
            sessionIdManager.debug("Complete called with session {}", param1);
        }
        if (param1 == null) {
            return;
        }
        Session v2 = ((ManagedSession)param1).getSession();
        try {
            this.sessionCache.putSession(v2.getId(), v2);
            return;
        }
        catch (Exception v3) {
            sessionIdManager.debug(v3);
            return;
        }
    }

    public void removeSession(HttpSession param1) {
        if (param1 == null) {
            return;
        }
        Session v2 = ((ManagedSession)param1).getSession();
        try {
            this.sessionCache.removeSessionFromCache(v2);
            return;
        }
        catch (Exception v3) {
            sessionIdManager.debug(v3);
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void doStart() throws Exception {
        JettyHttpServer v1 = this.getWebSocketHandler();
        this.sessionTracker = ContextHandler.getCurrentContext();
        this.classLoader = Thread.currentThread().getContextClassLoader();
        synchronized (v1) {
            block16: {
                Object v3;
                if (this.sessionCache == null) {
                    v3 = v1.getBean(SessionCacheFactory.class);
                    this.setSessionCache(v3 != null ? ((SessionCacheFactory)v3).createSessionCache(this) : new MemorySessionDataStore(this));
                    SessionStore v4 = null;
                    SessionDataStoreFactory v5 = v1.getBean(SessionDataStoreFactory.class);
                    v4 = v5 != null ? v5.createSessionDataStore(this) : new NullSessionCache();
                    this.sessionCache.setSessionIdManager(v4);
                }
                if (this.scheduler == null) {
                    this.scheduler = (SessionIdManager)v1.getHandler();
                    if (this.scheduler == null) {
                        v3 = v1.getClass().getClassLoader();
                        Thread.currentThread().setContextClassLoader((ClassLoader)v3);
                        try {
                            this.scheduler = new SessionIdManager2(v1);
                            v1.setHandler((FilterChainHandler)(Object)this.scheduler);
                            v1.addManagedLifeCycle(this.scheduler);
                            this.scheduler.start();
                        }
                        finally {
                            Thread.currentThread().setContextClassLoader(this.classLoader);
                        }
                    }
                    SessionHandler sessionHandler = this;
                    sessionHandler.addBean(sessionHandler.scheduler, false);
                    break block16;
                }
            }
            this.sessionStats = v1.getBean(ScheduledTaskExecutor.class);
            if (this.sessionStats == null) {
                this.sessionStats = new ScheduledExecutorScheduler2(String.format("Session-Scheduler-%d", this.hashCode()), false);
                this.initialized = true;
                this.sessionStats.start();
            }
        }
        if (this.sessionTracker != null) {
            String v2 = this.sessionTracker.getInitParameter("org.eclipse.jetty.servlet.SessionCookie");
            if (v2 != null) {
                this.cookieName = v2;
            }
            if ((v2 = this.sessionTracker.getInitParameter("org.eclipse.jetty.servlet.SessionIdPathParameterName")) != null) {
                this.setSessionPathParameter(v2);
            }
            if (this.cookieMaxAge == -1 && (v2 = this.sessionTracker.getInitParameter("org.eclipse.jetty.servlet.MaxAge")) != null) {
                this.cookieMaxAge = Integer.parseInt(v2.trim());
            }
            if (this.cookieComment == null) {
                this.cookieComment = this.sessionTracker.getInitParameter("org.eclipse.jetty.servlet.SessionDomain");
            }
            if (this.cookieConfigName == null) {
                this.cookieConfigName = this.sessionTracker.getInitParameter("org.eclipse.jetty.servlet.SessionPath");
            }
            if ((v2 = this.sessionTracker.getInitParameter("org.eclipse.jetty.servlet.CheckingRemoteSessionIdEncoding")) != null) {
                this.renewSessionId = Boolean.parseBoolean(v2);
            }
        }
        this.executor = new NetworkAddress(this.scheduler.getWorkerName(), this.sessionTracker);
        this.sessionCache.setSessionDataStore(this.executor);
        super.doStart();
    }

    @Override
    public void doStop22() throws Exception {
        this.shutdown();
        this.sessionCache.stop();
        if (this.initialized && this.sessionStats != null) {
            this.sessionStats.stop();
        }
        this.sessionStats = null;
        super.doStop22();
        this.classLoader = null;
    }

    public HttpSession getSession(String param1) {
        String v2 = this.getScheduler().renewSessionId(param1);
        Session v3 = this.getSessionById(v2);
        if (v3 != null && !v3.getLastNode().equals(param1)) {
            v3.setDirty(true);
        }
        return v3;
    }

    @ManagedAttribute(value="Session ID Manager")
    public SessionIdManager getScheduler() {
        return this.scheduler;
    }

    @ManagedAttribute(value="time before sessionIdManager session cookie is re-set (in lifeCycleListener)")
    public int getMaxInactiveInterval() {
        return this.refreshRate;
    }

    public boolean isCheckRemoteSessionEncoding() {
        return this.httpOnlyCookies;
    }

    public Cookie changeSessionId(HttpSession param1, String param2, boolean param3) {
        Cookie cookie;
        if (!this.isRenewSessionId()) {
            return null;
        }
        String v4 = this.cookieConfig.getPath() == null ? param2 : this.cookieConfig.getPath();
        v4 = StringCache.isBlank(v4) ? "/" : v4;
        String v5 = this.getSessionId(param1);
        cookie = new Cookie(SessionHandler.getSessionCookiePath(this.cookieConfig), v5, this.cookieConfig.getDomain(), v4, this.cookieConfig.getMaxAge(), this.cookieConfig.isHttpOnly(), this.cookieConfig.isSecure() || this.isCheckRemoteSessionEncoding() && param3, Cookie.stripQuotes(this.cookieConfig.getComment()), 0, Cookie.parseSameSite(this.cookieConfig.getComment()));
        return cookie;
    }

    public String getSessionPathParameter() {
        return this.cookiePath;
    }

    public boolean isRenewSessionId() {
        return this.persistSessions;
    }

    public boolean isSessionValid(HttpSession param1) {
        Session v2 = ((ManagedSession)param1).getSession();
        return v2.isIdle();
    }

    public String getExtendedId(HttpSession param1) {
        Session v2 = ((ManagedSession)param1).getSession();
        return v2.getId();
    }

    public String getSessionId(HttpSession param1) {
        Session v2 = ((ManagedSession)param1).getSession();
        return v2.getLastNode();
    }

    public HttpSession getSessionFromRequest(HttpServletRequest param1) {
        long v2 = System.currentTimeMillis();
        String v4 = this.scheduler.getClusterSessionId(param1, v2);
        Session v5 = this.sessionCache.newSessionFromRequest(param1, v4, v2, this.maxInactiveInterval > 0 ? (long)this.maxInactiveInterval * 1000L : -1L);
        v5.setLastNode(this.scheduler.renewSessionId(v4, param1));
        v5.getSessionData().setLastNode(this.scheduler.getWorkerName());
        try {
            this.sessionCache.addSessionToCache(v4, v5);
            Request v6 = Request.wrapRequest(param1);
            v6.setSessionAttribute(v5);
            v6.setSession(v5);
            this.serverConfig.recordRequest();
            if (param1 != null && param1.isSecure()) {
                v5.setAttribute("org.eclipse.jetty.security.sessionCreatedSecure", Boolean.TRUE);
            }
            this.notifySessionCreated(v5);
            return v5;
        }
        catch (Exception v6) {
            sessionIdManager.debug(v6);
            return null;
        }
    }

    public void setSessionPathParameter(String param1) {
        String string = param1 != null && !"none".equals(param1) ? param1 : (this.cookieDomain = null);
        this.cookiePath = param1 != null && !"none".equals(param1) ? ";" + this.cookieDomain + "=" : null;
    }

    public Session getSessionById(String param1) {
        try {
            Session v2 = this.sessionCache.getManagedSession(param1);
            if (v2 == null) {
                return null;
            }
            if (v2.renewExpiry(System.currentTimeMillis())) {
                try {
                    v2.invalidate();
                } catch (Exception v3) {
                    sessionIdManager.debug2("Invalidating session {} found to be expired when requested", param1);
                    sessionIdManager.debug(v3);
                }
                return null;
            }
            v2.setLastNode(this.scheduler.renewSessionId(param1, null));
            return v2;
        } catch (ProcessingException v2) {
            sessionIdManager.debug2("Error loading session {}", param1);
            sessionIdManager.debug(v2);
            try {
                this.getScheduler().removeInvalidSessionId(param1);
            } catch (Exception v3) {
                sessionIdManager.debug2("Error cross-context invalidating unreadable session {}", param1);
                sessionIdManager.debug(v3);
            }
            return null;
        } catch (Exception v2) {
            sessionIdManager.debug(v2);
            return null;
        }
    }

    public void shutdown() throws Exception {
        this.sessionCache.shutdown();
    }

    public SessionCache getSessionCache() {
        return this.sessionCache;
    }

    public void setSessionCache(SessionCache param1) {
        this.updateBean(this.sessionCache, param1);
        this.sessionCache = param1;
    }

    public Set<SessionTrackingMode> getEventListeners() {
        return eventListeners;
    }

    public Set<SessionTrackingMode> getTrackingModes() {
        return Collections.unmodifiableSet(this.virtualHosts);
    }

    public void setTrackingModes(Set<SessionTrackingMode> param1) {
        if (param1 != null && param1.size() > 1 && param1.contains((Object)SessionTrackingMode.SSL)) {
            throw new IllegalArgumentException("sessionTrackingModes specifies sessionIdManager combination of SessionTrackingMode.SSL with sessionIdManager session tracking mode other than SessionTrackingMode.SSL");
        }
        this.virtualHosts = new HashSet<SessionTrackingMode>(param1);
        this.persistSessions = this.virtualHosts.contains((Object)SessionTrackingMode.COOKIE);
        this.lazyLoad = this.virtualHosts.contains((Object)SessionTrackingMode.URL);
    }

    public boolean isCookieTracking() {
        return this.lazyLoad;
    }

    public SessionCookieConfig getSessionCookieConfig() {
        return this.cookieConfig;
    }

    @ManagedAttribute(value="check remote session id encoding")
    public boolean isSecureCookies() {
        return this.renewSessionId;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void setSessionCookie(String param1, String param2, String param3, String param4) {
        Session v5;
        try {
            v5 = this.sessionCache.newSessionWithTimestamps(param1, param3, param2, param4);
        }
        catch (Exception v6) {
            this.sessionIdManager.debug(v6);
            return;
        }
        if (v5 == null) {
            return;
        }
        this.notifySessionIdChanged(v5, param1);
        try {
            this.sessionCache.putSession(param3, v5);
        } catch (Exception v6) {
            sessionIdManager.debug(v6);
        }
    }

    public void addSession(Session param1) {
        this.sessionStoreConfig.record(Math.round((double)(System.currentTimeMillis() - param1.getSessionData().getExpiry()) / 1000.0));
    }

    public void setCookieName(String param1) {
        if (StringCache.isAscii(param1)) {
            return;
        }
        try {
            Session v2 = this.sessionCache.getSessionFromCache(param1);
            if (v2 == null) {
                return;
            }
            try {
                if (v2.isNew2()) {
                    try {
                        this.notifySessionDestroyed(v2);
                    } catch (Exception v3) {
                        sessionIdManager.debug(v3);
                    }
                    v2.markInvalid();
                }
            } catch (IllegalStateException v3) {
                if (sessionIdManager.isDebugEnabled()) {
                    sessionIdManager.debug("Session {} already invalid", v2);
                }
                sessionIdManager.fatal(v3);
            }
        } catch (Exception v2) {
            sessionIdManager.debug(v2);
        }
    }

    public void initialize() {
        if (this.isStopping()) return;
        if (this.isStopped()) {
            return;
        }
        if (sessionIdManager.isDebugEnabled()) {
            sessionIdManager.debug("{} scavenging sessions", this);
        }
        String[] v1 = this.defaultSessionIds.toArray(new String[0]);
        Set<String> v2 = new HashSet<String>(Arrays.asList(v1));
        this.defaultSessionIds.removeAll(v2);
        if (sessionIdManager.isDebugEnabled()) {
            sessionIdManager.debug("{} scavenging session ids {}", this, v2);
        }
        Iterator<String> v3;
        try {
            v2 = this.sessionCache.evictIdleSessions(v2);
            v3 = v2.iterator();
        }
        catch (Exception v4e) {
            sessionIdManager.debug(v4e);
            return;
        }
        while (v3.hasNext()) {
            String v4 = v3.next();
            try {
                this.getScheduler().addInvalidSessionId(v4);
            }
            catch (Exception v5) {
                sessionIdManager.debug(v5);
            }
        }
    }

    public void scheduleSessionTimeout(Session param1, long param2) {
        ReentrantLockGuard.LockHandle v4;
        block13: {
            block14: {
                block12: {
                    block10: {
                        block11: {
                            block9: {
                                if (param1 == null) {
                                    return;
                                }
                                v4 = param1.getLock();
                                if (param1.getCreated() <= 0L) break block9;
                                if (v4 == null) return;
                                v4.close();
                                return;
                            }
                            try {
                                if (sessionIdManager.isDebugEnabled()) {
                                    sessionIdManager.debug("Inspecting session {}, valid={}", param1.getId(), param1.isIdle());
                                }
                                if (param1.isIdle()) break block10;
                                break block11;
                            }
                            catch (Throwable v5) {
                                if (v4 != null) {
                                    try {
                                        v4.close();
                                    } catch (Throwable v6) {
                                        v5.addSuppressed(v6);
                                    }
                                }
                                throw v5;
                            }
                        }
                        if (v4 == null) return;
                        v4.close();
                        return;
                    }
                    if (!param1.renewExpiry(param2)) break block12;
                    if (this.scheduler.getSessionIdFactory() == null) break block13;
                    break block14;
                }
                this.sessionCache.evictSession(param1);
                break block13;
            }
            if (this.scheduler.getSessionIdFactory().getScavengeInterval() > 0L) {
                this.defaultSessionIds.add(param1.getId());
                if (sessionIdManager.isDebugEnabled()) {
                    sessionIdManager.debug("Session {} is candidate for expiry", param1.getId());
                }
            }
        }
        if (v4 == null) return;
        v4.close();
    }

    public boolean isSessionIdInUse(String param1) throws Exception {
        return this.sessionCache.isSessionIdValid(param1);
    }

    public ScheduledTaskExecutor getSessionStats() {
        return this.sessionStats;
    }

    public static String getSessionCookiePath(SessionCookieConfig param0) {
        if (param0 == null || param0.getName() == null) {
            return "JSESSIONID";
        }
        return param0.getName();
    }

   public void notifyAttributeChanged(Session param1, String param2, Object param3, Object param4) {
      if (!this.attributeListeners.isEmpty()) {
         var v5 = new HttpSessionBindingEvent(param1, param2, param3 == null ? param4 : param3);

         for (HttpSessionAttributeListener v7 : this.attributeListeners) {
            if (param3 == null) {
               v7.attributeAdded(v5);
            } else if (param4 == null) {
               v7.attributeRemoved(v5);
            } else {
               v7.attributeReplaced(v5);
            }
         }
      }
   }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
   public void handleInvalidSession(String param1, Request param2, HttpServletRequest param3, HttpServletResponse param4) throws IOException, ServletException {
      SessionHandler v5 = null;
      HttpSession v6 = null;
      HttpSession v7 = null;

      try {
         if (sessionIdManager.isDebugEnabled()) {
            sessionIdManager.debug("Entering scope {}, dispatch={} asyncstarted={}", this, param2.getDispatcherType(), param2.isAsyncStarted());
         }

         switch (param2.getDispatcherType()) {
            case REQUEST:
               param2.setSessionAttribute(null);
               this.trackSessionCookie(param2, param3);
               v7 = param2.getSession(false);
               param2.setSessionHandler(this);
               param2.setSessionAttribute(v7);
               break;
            case ASYNC:
            case ERROR:
            case FORWARD:
            case INCLUDE:
               v5 = param2.getSessionHandler();
               v6 = param2.getSession(false);
               if (v5 != this) {
                  v7 = param2.getSession(this);
                  if (v7 == null) {
                     param2.setSessionAttribute(null);
                     this.trackSessionCookie(param2, param3);
                     v7 = param2.getSession(false);
                  }

                  param2.setSessionAttribute(v7);
                  param2.setSessionHandler(this);
               }
         }

         if (v7 != null && v5 != this) {
            Cookie v8 = this.getManagedSession(v7, param3.isSecure());
            if (v8 != null && (param3.getDispatcherType() == DispatcherType.ASYNC || param3.getDispatcherType() == DispatcherType.REQUEST)) {
               param2.getHttpVersion().replaceCookie(v8);
            }
         }

         if (sessionIdManager.isDebugEnabled()) {
            sessionIdManager.debug("sessionHandler={} session={}", this, v7);
         }

         if (this.previousRequest != null) {
            this.previousRequest.handleInvalidSession(param1, param2, param3, param4);
         } else if (this.currentRequest != null) {
            this.currentRequest.handleRequestedSession(param1, param2, param3, param4);
         } else {
            this.handleRequestedSession(param1, param2, param3, param4);
         }
      } finally {
         if (sessionIdManager.isDebugEnabled()) {
            sessionIdManager.debug(
               "Leaving scope {} dispatch={}, async={}, session={}, oldsession={}, oldsessionhandler={}",
               this,
               param2.getDispatcherType(),
               param2.isAsyncStarted(),
               param2.getSession(false),
               v6,
               v5
            );
         }

         if (v5 != null && v5 != this) {
            param2.setSessionHandler(v5);
            param2.setSessionAttribute(v6);
         }
      }
   }

    @Override
    public void handleRequestedSession(String param1, Request param2, HttpServletRequest param3, HttpServletResponse param4) throws IOException, ServletException {
        this.fireRequestCompleted(param1, param2, param3, param4);
    }

   public void trackSessionCookie(Request param1, HttpServletRequest param2) {
      var v3 = param2.getRequestedSessionId();
      if (v3 != null) {
         var var14 = this.getSession(v3);
         if (var14 != null && this.isSessionValid(var14)) {
            param1.setSession(var14);
            param1.setSessionAttribute(var14);
         }
      } else if (DispatcherType.REQUEST.equals(param1.getDispatcherType())) {
         var v4 = false;
         HttpSession v5 = null;
         if (this.isRenewSessionId()) {
            var v6 = param2.getCookies();
            if (v6 != null && v6.length > 0) {
               var v7 = getSessionCookiePath(this.getSessionCookieConfig());

               for (javax.servlet.http.Cookie v11 : v6) {
                  if (v7.equalsIgnoreCase(v11.getName())) {
                     String v12 = v11.getValue();
                     v4 = true;
                     if (sessionIdManager.isDebugEnabled()) {
                        sessionIdManager.debug("Got Session ID {} from cookie {}", v12, v7);
                     }

                     if (v5 == null) {
                        var v13 = this.getSession(v12);
                        if (v13 != null && this.isSessionValid(v13)) {
                           v3 = v12;
                           v5 = v13;
                           param1.setSession(v13);
                           param1.setSessionAttribute(v13);
                           if (sessionIdManager.isDebugEnabled()) {
                              sessionIdManager.debug("Selected session {}", v13);
                           }
                        } else {
                           if (sessionIdManager.isDebugEnabled()) {
                              sessionIdManager.debug("No session found for session cookie id {}", v12);
                           }

                           if (v3 == null) {
                              v3 = v12;
                           }
                        }
                     } else if (!v5.getId().equals(this.getScheduler().renewSessionId(v12))) {
                        var var21 = this.getSession(v12);
                        if (var21 != null && this.isSessionValid(var21)) {
                           param1.setSession(var21);
                           if (sessionIdManager.isDebugEnabled()) {
                              sessionIdManager.debug("Multiple different valid session ids: {}, {}", v3, v12);
                           }

                           throw new HttpException("Duplicate valid session cookies: " + v3 + " ," + v12);
                        }
                     } else if (sessionIdManager.isDebugEnabled()) {
                        sessionIdManager.debug("Duplicate valid session cookie id: {}", v12);
                     }
                  }
               }
            }
         }

         if (this.isCookieTracking() && v3 == null) {
            var var16 = param2.getRequestURI();
            var var17 = this.getSessionPathParameter();
            if (var17 != null) {
               int v8 = var16.indexOf(var17);
               if (v8 >= 0) {
                  v8 += var17.length();

                  int var19;
                  for (var19 = v8; var19 < var16.length(); var19++) {
                     int var20 = var16.charAt(var19);
                     if (var20 == ';' || var20 == '#' || var20 == '?' || var20 == '/') {
                        break;
                     }
                  }

                  v3 = var16.substring(v8, var19);
                  v4 = false;
                  if (sessionIdManager.isDebugEnabled()) {
                     sessionIdManager.debug("Got Session ID {} from URL", v3);
                  }

                  v5 = this.getSession(v3);
                  if (v5 != null && this.isSessionValid(v5)) {
                     param1.setSession(v5);
                     param1.setSessionAttribute(v5);
                  }
               }
            }
         }

         param1.setProtocol(v3);
         param1.setHandled(v3 != null && v4);
      }
   }

    @Override
    public String toString() {
        return String.format("%lifeCycleListener%d==dftMaxIdleSec=%d", this.getClass().getName(), this.hashCode(), this.maxInactiveInterval);
    }

    public final class SessionCookieConfigImpl
    implements SessionCookieConfig {
        @Override
        public String getComment() {
            return SessionHandler.this.cookieValuePrefix;
        }

        @Override
        public String getDomain() {
            return SessionHandler.this.cookieComment;
        }

        @Override
        public int getMaxAge() {
            return SessionHandler.this.cookieMaxAge;
        }

        @Override
        public String getName() {
            return SessionHandler.this.cookieName;
        }

        @Override
        public String getPath() {
            return SessionHandler.this.cookieConfigName;
        }

        @Override
        public boolean isHttpOnly() {
            return SessionHandler.this.checkRemoteSessionEncoding;
        }

        @Override
        public boolean isSecure() {
            return SessionHandler.this.secureRequestOnly;
        }

        @Override
        public void setComment(String param1) {
            if (SessionHandler.this.sessionTracker != null && SessionHandler.this.sessionTracker.getContextHandler().isAvailable()) {
                throw new IllegalStateException("CookieConfig cannot be set after ServletContext is started");
            }
            SessionHandler.this.cookieValuePrefix = param1;
        }

        @Override
        public void setDomain(String param1) {
            if (SessionHandler.this.sessionTracker != null && SessionHandler.this.sessionTracker.getContextHandler().isAvailable()) {
                throw new IllegalStateException("CookieConfig cannot be set after ServletContext is started");
            }
            SessionHandler.this.cookieComment = param1;
        }

        @Override
        public void setHttpOnly(boolean param1) {
            if (SessionHandler.this.sessionTracker != null && SessionHandler.this.sessionTracker.getContextHandler().isAvailable()) {
                throw new IllegalStateException("CookieConfig cannot be set after ServletContext is started");
            }
            SessionHandler.this.checkRemoteSessionEncoding = param1;
        }

        @Override
        public void setMaxAge(int param1) {
            if (SessionHandler.this.sessionTracker != null && SessionHandler.this.sessionTracker.getContextHandler().isAvailable()) {
                throw new IllegalStateException("CookieConfig cannot be set after ServletContext is started");
            }
            SessionHandler.this.cookieMaxAge = param1;
        }

        @Override
        public void setName(String param1) {
            if (SessionHandler.this.sessionTracker != null && SessionHandler.this.sessionTracker.getContextHandler().isAvailable()) {
                throw new IllegalStateException("CookieConfig cannot be set after ServletContext is started");
            }
            if ("".equals(param1)) {
                throw new IllegalArgumentException("Blank cookie name");
            }
            if (param1 != null) {
                Syntax.requireValidToken(param1, "Bad Session cookie name");
            }
            SessionHandler.this.cookieName = param1;
        }

        @Override
        public void setPath(String param1) {
            if (SessionHandler.this.sessionTracker != null && SessionHandler.this.sessionTracker.getContextHandler().isAvailable()) {
                throw new IllegalStateException("CookieConfig cannot be set after ServletContext is started");
            }
            SessionHandler.this.cookieConfigName = param1;
        }

        @Override
        public void setSecure(boolean param1) {
            if (SessionHandler.this.sessionTracker != null && SessionHandler.this.sessionTracker.getContextHandler().isAvailable()) {
                throw new IllegalStateException("CookieConfig cannot be set after ServletContext is started");
            }
            SessionHandler.this.secureRequestOnly = param1;
        }
    }

    public static interface ManagedSession
    extends HttpSession {
        public Session getSession();
    }
}

