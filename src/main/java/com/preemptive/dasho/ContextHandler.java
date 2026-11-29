package com.preemptive.dasho;

import com.preemptive.dasho.AbstractResourceHandle;
import com.preemptive.dasho.AnnotationConfig;
import com.preemptive.dasho.AttributeContext;
import com.preemptive.dasho.AttributesMap;
import com.preemptive.dasho.CancellableTask;
import com.preemptive.dasho.ClassLoaderDumper;
import com.preemptive.dasho.ClassLoaderUtils;
import com.preemptive.dasho.CompletedFuture;
import com.preemptive.dasho.ContextPathServlet;
import com.preemptive.dasho.Dispatcher2;
import com.preemptive.dasho.DumpRecord;
import com.preemptive.dasho.ErrorHandler;
import com.preemptive.dasho.FilterChainHandler;
import com.preemptive.dasho.HandlerContainer;
import com.preemptive.dasho.HandlerWrapper;
import com.preemptive.dasho.HttpUri;
import com.preemptive.dasho.JettyHttpServer;
import com.preemptive.dasho.KeyStoreAliasChecker;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ManagedAttributeRegistrar;
import com.preemptive.dasho.MultipleExceptionsException;
import com.preemptive.dasho.OptionLookup;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.RequestScopeContext;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.StringCache;
import com.preemptive.dasho.URIUtil;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.security.AccessController;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Enumeration;
import java.util.EventListener;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import javax.servlet.DispatcherType;
import javax.servlet.Filter;
import javax.servlet.FilterRegistration;
import javax.servlet.RequestDispatcher;
import javax.servlet.Servlet;
import javax.servlet.ServletContext;
import javax.servlet.ServletContextAttributeEvent;
import javax.servlet.ServletContextAttributeListener;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.ServletException;
import javax.servlet.ServletRegistration;
import javax.servlet.ServletRequestAttributeListener;
import javax.servlet.ServletRequestEvent;
import javax.servlet.ServletRequestListener;
import javax.servlet.SessionCookieConfig;
import javax.servlet.SessionTrackingMode;
import javax.servlet.descriptor.JspConfigDescriptor;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSessionAttributeListener;
import javax.servlet.http.HttpSessionIdListener;
import javax.servlet.http.HttpSessionListener;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.LifeCycle;

@ManagedObject(value="URI Context")
public class ContextHandler
extends RequestScopeContext
implements AttributeContext,
CancellableTask {
    public static final Class<?>[] SUPPORTED_LISTENERS = new Class[]{ServletContextListener.class, ServletContextAttributeListener.class, ServletRequestListener.class, ServletRequestAttributeListener.class, HttpSessionIdListener.class, HttpSessionListener.class, HttpSessionAttributeListener.class};
    private static final Logger LOG = ResourceLoader.getLogger(ContextHandler.class);
    private static final ThreadLocal<Context> CURRENT_CONTEXT = new ThreadLocal();
    private static String SERVER_INFO = "jetty/" + JettyHttpServer.getVersion();
    public ContextStatus contextStatus = ContextStatus.NOTSET;
    public Context scontext;
    private final AttributesMap attributes;
    private final Map<String, String> initParams;
    private ClassLoader classLoader;
    private String contextPath = "/";
    private String encodedContextPath = "/";
    private String displayName;
    private AbstractResourceHandle baseResource;
    private OptionLookup mimeTypes;
    private Map<String, String> localeEncodings;
    private String[] welcomeFiles;
    private ErrorHandler errorHandler;
    private String[] virtualHosts;
    private boolean[] virtualHostsWild;
    private String[] virtualHostsPort;
    private Logger contextLogger;
    private boolean allowNullPathInfo;
    private int maxFormKeys = Integer.getInteger("org.eclipse.jetty.server.Request.maxFormKeys", 1000);
    private int maxFormContentSize = Integer.getInteger("org.eclipse.jetty.server.Request.maxFormContentSize", 200000);
    private boolean compactPath = false;
    private boolean initialized = false;
    private final List<EventListener> eventListeners = new CopyOnWriteArrayList<EventListener>();
    private final List<EventListener> programmaticListeners = new CopyOnWriteArrayList<EventListener>();
    private final List<ServletContextListener> contextListeners = new CopyOnWriteArrayList<ServletContextListener>();
    private final List<ServletContextListener> destroyedContextListeners = new ArrayList<ServletContextListener>();
    private final List<ServletContextAttributeListener> contextAttributeListeners = new CopyOnWriteArrayList<ServletContextAttributeListener>();
    private final List<ServletRequestListener> requestListeners = new CopyOnWriteArrayList<ServletRequestListener>();
    private final List<ServletRequestAttributeListener> requestAttributeListeners = new CopyOnWriteArrayList<ServletRequestAttributeListener>();
    private final List<ContextScopeListener> contextScopeListeners = new CopyOnWriteArrayList<ContextScopeListener>();
    private final List<EventListener> pendingEventListeners = new CopyOnWriteArrayList<EventListener>();
    private String[] protectedTargets;
    private final List<AliasCheck> aliasChecks = new CopyOnWriteArrayList<AliasCheck>();
    private final AtomicReference<Availability> availability = new AtomicReference<Availability>(Availability.STOPPED);

    public static Context getCurrentContext() {
        return CURRENT_CONTEXT.get();
    }

    public static ContextHandler getContext(ServletContext param0) {
        if (param0 instanceof Context) {
            return ((Context)param0).getContextHandler();
        }
        Context v1 = ContextHandler.getCurrentContext();
        if (v1 != null) {
            return v1.getContextHandler();
        }
        return null;
    }

    public static String getServerInfo() {
        return SERVER_INFO;
    }

    public ContextHandler() {
        this(null, null, null);
    }

    public ContextHandler(HandlerContainer param1, String param2) {
        this(null, param1, param2);
    }

    private ContextHandler(Context param1, HandlerContainer param2, String param3) {
        this.scontext = param1 == null ? new Context() : param1;
        this.attributes = new AttributesMap();
        this.initParams = new HashMap<String, String>();
        this.addAliasCheck(new KeyStoreAliasChecker(this));
        if (param3 != null) {
            this.setContextPath(param3);
        }
        if (param2 instanceof HandlerWrapper) {
            ((HandlerWrapper)param2).addServletMapping(this);
            return;
        }
        if (!(param2 instanceof AnnotationConfig)) return;
        ((AnnotationConfig)param2).addAnnotation(this);
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        this.dumpObjects(param1, param2, new Object[]{new ClassLoaderDumper(this.getClassLoader()), new DumpRecord("eventListeners " + this, this.eventListeners), new DumpRecord("handler attributes " + this, ((AttributesMap)this.getAttributes()).entrySet()), new DumpRecord("context attributes " + this, ((AttributesMap)this.getServletContext()).entrySet()), new DumpRecord("initparams " + this, this.getInitParams().entrySet())});
    }

    public Context getServletContext() {
        return this.scontext;
    }

    @Override
    public void setServer(JettyHttpServer param1) {
        super.setServer(param1);
        if (this.errorHandler != null) {
            this.errorHandler.setServer(param1);
        }
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    @ManagedAttribute(value="Virtual hosts accepted by the context", readonly=true)
    public String[] getVirtualHosts() {
        if (this.virtualHosts == null) {
            return null;
        }
        String[] v1 = new String[this.virtualHosts.length];
        int v2 = 0;
        boolean bl = true;
        StringBuilder v3 = new StringBuilder();
        while (true) {
            if (!bl || (bl = false) || !true) {
                v1[v2] = v3.toString();
                ++v2;
            }
            if (v2 >= this.virtualHosts.length) {
                return v1;
            }
            v3 = new StringBuilder();
            if (this.virtualHostsWild[v2]) {
                v3.append("*");
            }
            if (this.virtualHosts[v2] != null) {
                v3.append(this.virtualHosts[v2]);
            }
            if (this.virtualHostsPort[v2] == null) continue;
            v3.append("@").append(this.virtualHostsPort[v2]);
        }
    }

    @Override
    public Object getAttribute(String param1) {
        return this.attributes.getAttribute(param1);
    }

    @Override
    public Enumeration<String> getAttributeNames() {
        return AttributesMap.enumerationOf(this.attributes);
    }

    public AttributeContext getAttributes() {
        return this.attributes;
    }

    public ClassLoader getClassLoader() {
        return this.classLoader;
    }

    @ManagedAttribute(value="The file classpath")
    public String getClassPath() {
        if (this.classLoader == null) return null;
        if (!(this.classLoader instanceof URLClassLoader)) {
            return null;
        }
        URLClassLoader v1 = (URLClassLoader)this.classLoader;
        URL[] v2 = v1.getURLs();
        StringBuilder v3 = new StringBuilder();
        int v4 = 0;
        boolean bl = true;
        while (true) {
            if (!bl || (bl = false) || !true) {
                ++v4;
            }
            if (v4 >= v2.length) {
                if (v3.length() != 0) return v3.toString();
                return null;
            }
            try {
                AbstractResourceHandle v5 = this.newResource(v2[v4]);
                File v6 = v5.getFile();
                if (v6 == null || !v6.exists()) continue;
                if (v3.length() > 0) {
                    v3.append(File.pathSeparatorChar);
                }
                v3.append(v6.getAbsolutePath());
            }
            catch (IOException v5) {
                LOG.debugThrowable(v5);
                continue;
            }
            break;
        }
        return v3.toString();
    }

    @ManagedAttribute(value="True if URLs are compacted to replace the multiple '/'s with a single '/'")
    public String getContextPath() {
        return this.contextPath;
    }

    public String getEncodedContextPath() {
        return this.encodedContextPath;
    }

    public String getContextPathOrEmpty() {
        String v1 = this.getEncodedContextPath();
        return "/".equals(v1) ? "" : v1;
    }

    public String getInitParameter(String param1) {
        return this.initParams.get(param1);
    }

    public Enumeration<String> getInitParameterNames() {
        return Collections.enumeration(this.initParams.keySet());
    }

    @ManagedAttribute(value="Initial Parameter map for the context")
    public Map<String, String> getInitParams() {
        return this.initParams;
    }

    @ManagedAttribute(value="Display name of the Context", readonly=true)
    public String getDisplayName() {
        return this.displayName;
    }

    public EventListener[] getEventListeners() {
        return this.eventListeners.toArray(new EventListener[0]);
    }

    public void setEventListeners(EventListener[] param1) {
        this.contextScopeListeners.clear();
        this.contextListeners.clear();
        this.contextAttributeListeners.clear();
        this.requestListeners.clear();
        this.requestAttributeListeners.clear();
        this.eventListeners.clear();
        if (param1 != null) {
            for (EventListener v4 : param1) {
                this.addEventListener(v4);
            }
        }
    }

    public void addEventListener(EventListener param1) {
        this.eventListeners.add(param1);
        if (!this.isStarted() && !this.isStarting()) {
            this.pendingEventListeners.add(param1);
        }
        if (param1 instanceof ContextScopeListener) {
            this.contextScopeListeners.add((ContextScopeListener)param1);
            if (CURRENT_CONTEXT.get() != null) {
                ((ContextScopeListener)param1).enterScope(CURRENT_CONTEXT.get(), null, "Listener registered");
            }
        }
        if (param1 instanceof ServletContextListener) {
            this.contextListeners.add((ServletContextListener)param1);
        }
        if (param1 instanceof ServletContextAttributeListener) {
            this.contextAttributeListeners.add((ServletContextAttributeListener)param1);
        }
        if (param1 instanceof ServletRequestListener) {
            this.requestListeners.add((ServletRequestListener)param1);
        }
        if (!(param1 instanceof ServletRequestAttributeListener)) return;
        this.requestAttributeListeners.add((ServletRequestAttributeListener)param1);
    }

    public void removeEventListener(EventListener param1) {
        this.eventListeners.remove(param1);
        if (param1 instanceof ContextScopeListener) {
            this.contextScopeListeners.remove(param1);
        }
        if (param1 instanceof ServletContextListener) {
            this.contextListeners.remove(param1);
            this.destroyedContextListeners.remove(param1);
        }
        if (param1 instanceof ServletContextAttributeListener) {
            this.contextAttributeListeners.remove(param1);
        }
        if (param1 instanceof ServletRequestListener) {
            this.requestListeners.remove(param1);
        }
        if (param1 instanceof ServletRequestAttributeListener) {
            this.requestAttributeListeners.remove(param1);
        }
    }

    public void addProgrammaticListener(EventListener param1) {
        this.programmaticListeners.add(param1);
    }

    public boolean isProgrammaticListener(EventListener param1) {
        return this.programmaticListeners.contains(param1);
    }

    @Override
    @ManagedAttribute(value="true for graceful shutdown, which allows existing requests to complete")
    public boolean isRunning() {
        return this.availability.get() == Availability.SHUTDOWN;
    }

    @Override
    public Future<Void> startTask() {
        block4: while (true) {
            Availability v1 = this.availability.get();
            switch (v1) {
                case STARTING: 
                case AVAILABLE: 
                case UNAVAILABLE: {
                    if (this.availability.compareAndSet(v1, Availability.SHUTDOWN)) break block4;
                    continue block4;
                }
                case STOPPED: {
                    return new CompletedFuture(new IllegalStateException(this.getState()));
                }
            }
            break;
        }
        return new CompletedFuture(true);
    }

    public boolean isAvailable() {
        return this.availability.get() == Availability.AVAILABLE;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void doStart() throws Exception {
        this.availability.set(Availability.STARTING);
        if (this.contextPath == null) {
            throw new IllegalStateException("Null contextPath");
        }
        if (this.contextLogger == null) {
            this.contextLogger = ResourceLoader.getNamedLogger(ContextHandler.class.getName() + this.getLoggerNameSuffix());
        }
        ClassLoader v1 = null;
        Thread v2 = null;
        Context v3 = null;
        this.attributes.setAttribute("org.eclipse.jetty.server.Executor", this.getWebSocketHandler().getThreadPool());
        if (this.mimeTypes == null) {
            this.mimeTypes = new OptionLookup();
        }
        try {
            if (this.classLoader != null) {
                v2 = Thread.currentThread();
                v1 = v2.getContextClassLoader();
                v2.setContextClassLoader(this.classLoader);
            }
            v3 = CURRENT_CONTEXT.get();
            CURRENT_CONTEXT.set(this.scontext);
            this.enterScope(null, this.getState());
            this.startResourceFactories();
            this.startContextListeners();
            this.availability.compareAndSet(Availability.STARTING, Availability.AVAILABLE);
            LOG.info("Started {}", this);
            this.availability.compareAndSet(Availability.STARTING, Availability.UNAVAILABLE);
        } catch (Throwable v4) {
            this.exitScope(null);
            CURRENT_CONTEXT.set(v3);
            if (this.classLoader != null && v2 != null) {
                v2.setContextClassLoader(v1);
            }
            throw v4 instanceof Exception ? (Exception)v4 : new RuntimeException(v4);
        }
        this.exitScope(null);
        CURRENT_CONTEXT.set(v3);
        if (this.classLoader != null && v2 != null) {
            v2.setContextClassLoader(v1);
        }
    }

    private final String getLoggerNameSuffix() {
        String v1;
        block6: {
            block5: {
                v1 = this.getDisplayName();
                if (!StringCache.isAscii(v1)) break block5;
                v1 = this.getContextPath();
                if (v1 != null && v1.startsWith("/")) {
                    v1 = v1.substring(1);
                }
                if (StringCache.isAscii(v1)) break block6;
            }
            return '.' + v1.replaceAll("\\W", "_");
        }
        v1 = "ROOT";
        return '.' + v1.replaceAll("\\W", "_");
    }

    public void startResourceFactories() throws Exception {
        String v1 = this.initParams.get("org.eclipse.jetty.server.context.ManagedAttributes");
        if (v1 != null) {
            this.addEventListener(new ManagedAttributeRegistrar(this, StringCache.splitLines(v1)));
        }
        super.doStart();
    }

    public void startContextListeners() throws Exception {
        switch (this.contextStatus) {
            case NOTSET: {
                try {
                    this.destroyedContextListeners.clear();
                    if (!this.contextListeners.isEmpty()) {
                        ServletContextEvent v1 = new ServletContextEvent(this.scontext);
                        for (ServletContextListener v3 : this.contextListeners) {
                            this.invokeContextInitialized(v3, v1);
                            this.destroyedContextListeners.add(v3);
                        }
                    }
                }
                finally {
                    this.contextStatus = ContextStatus.INITIALIZED;
                }
                break;
            }
            default:
                break;
        }
    }

    /*
     * Exception decompiling
     */
   public void stopContextListeners() throws Exception {
      switch (this.contextStatus) {
         case INITIALIZED:
            try {
               MultipleExceptionsException v1 = new MultipleExceptionsException();
               ServletContextEvent v2 = new ServletContextEvent(this.scontext);
               Collections.reverse(this.destroyedContextListeners);

               for (ServletContextListener v4 : this.destroyedContextListeners) {
                  try {
                     this.invokeContextDestroyed(v4, v2);
                  } catch (Exception var9) {
                     v1.addCause(var9);
                  }
               }

               v1.printAll();
            } finally {
               this.contextStatus = ContextHandler.ContextStatus.DESTROYED;
            }
      }
   }

    public void stopHandler() throws Exception {
        super.doStop22();
    }

    public void invokeContextInitialized(ServletContextListener param1, ServletContextEvent param2) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("contextInitialized: {}->{}", param2, param1);
        }
        param1.contextInitialized(param2);
    }

    public void invokeContextDestroyed(ServletContextListener param1, ServletContextEvent param2) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("contextDestroyed: {}->{}", param2, param1);
        }
        param1.contextDestroyed(param2);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void doStop22() throws Exception {
        MultipleExceptionsException v1 = null;
        if (this.getStopTimeout() > 0L) {
            try {
                this.stopComponents(null);
            } catch (MultipleExceptionsException var15) {
                v1 = var15;
            }
        }

        this.availability.set(Availability.STOPPED);
        ClassLoader v2 = null;
        ClassLoader v3 = null;
        Thread v4 = null;
        Context v5 = ContextHandler.CURRENT_CONTEXT.get();
        this.enterScope(null, "doStop");
        ContextHandler.CURRENT_CONTEXT.set(this.scontext);

        try {
            if (this.classLoader != null) {
                v3 = this.classLoader;
                v4 = Thread.currentThread();
                v2 = v4.getContextClassLoader();
                v4.setContextClassLoader(this.classLoader);
            }

            this.stopHandler();
            this.stopContextListeners();
            this.setEventListeners(this.pendingEventListeners.toArray(new EventListener[0]));
            this.pendingEventListeners.clear();
            if (this.errorHandler != null) {
                this.errorHandler.stop();
            }

            for (EventListener v7 : this.programmaticListeners) {
                this.removeEventListener(v7);
                if (v7 instanceof ContextScopeListener) {
                    try {
                        ((ContextScopeListener)v7).exitScope(this.scontext, null);
                    } catch (Throwable var14) {
                        LOG.debug(var14);
                    }
                }
            }

            this.programmaticListeners.clear();
        } catch (Throwable var16) {
            if (v1 == null) {
                v1 = new MultipleExceptionsException();
            }

            v1.addCause(var16);
        } finally {
            this.contextStatus = ContextStatus.NOTSET;
            ContextHandler.CURRENT_CONTEXT.set(v5);
            this.exitScope(null);
            LOG.info("Stopped {}", this);
            if ((v2 == null || v2 != v3) && v4 != null) {
                v4.setContextClassLoader(v2);
            }

            this.scontext.clear();
        }

        if (v1 != null) {
            v1.printAll();
        }
    }

   public boolean checkVirtualHost(Request param1) {
      if (this.virtualHosts != null && this.virtualHosts.length != 0) {
         var v2 = this.normalizeVirtualHost(param1.getServerName());
         var v3 = param1.getInputStreamWrapper().getConnector().getProtocol();

         for (int v4 = 0; v4 < this.virtualHosts.length; v4++) {
            var v5 = this.virtualHosts[v4];
            var v6 = this.virtualHostsPort[v4];
            if (v6 != null) {
               if (!v6.equalsIgnoreCase(v3)) {
                  continue;
               }

               if (v5 == null) {
                  return true;
               }
            }

            if (v5 != null) {
               if (this.virtualHostsWild[v4]) {
                  int v7 = v2.indexOf(".");
                  if (v7 >= 0 && v2.substring(v7).equalsIgnoreCase(v5)) {
                     return true;
                  }
               } else if (v2.equalsIgnoreCase(v5)) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return true;
      }
   }

    public boolean checkContextPath(String param1) {
        if (this.contextPath.length() <= 1) return true;
        if (!param1.startsWith(this.contextPath)) {
            return false;
        }
        if (param1.length() <= this.contextPath.length()) return true;
        if (param1.charAt(this.contextPath.length()) != '/') return false;
        return true;
    }

   public boolean checkRequest(String param1, Request param2, HttpServletResponse param3) throws IOException {
      var v4 = param2.getDispatcherType();
      if (!this.checkVirtualHost(param2)) {
         return false;
      } else if (!this.checkContextPath(param1)) {
         return false;
      } else if (!this.allowNullPathInfo && this.contextPath.length() == param1.length() && this.contextPath.length() > 1) {
         param2.setSecure(true);
         var v5 = param2.getQueryString();
         param2.getHttpVersion().sendRedirectWithCode(302, param2.getRequestURI() + (v5 == null ? "/" : "/?" + v5), true);
         return false;
      } else {
         switch ((ContextHandler.Availability)this.availability.get()) {
            case STOPPED:
               return false;
            case STARTING:
            case AVAILABLE:
            default:
               if (DispatcherType.REQUEST.equals(v4) && param2.isInputAvailable()) {
                  return false;
               }

               return true;
            case UNAVAILABLE:
            case SHUTDOWN:
               param2.setSecure(true);
               param3.sendError(503);
               return false;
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
        if (LOG.isDebugEnabled()) {
            LOG.debug("scope {}|{}|{} @ {}", param2.getContextPath(), param2.getServletPath(), param2.getPathInfo(), this);
        }
        String v5 = null;
        String v6 = null;
        String v7 = null;
        ClassLoader v8 = null;
        Thread v9 = null;
        String v10 = param1;
        DispatcherType v11 = param2.getDispatcherType();
        Context v12 = param2.getRemoteAddress();
        if (v12 != this.scontext) {
            if (DispatcherType.REQUEST.equals((Object)v11) || DispatcherType.ASYNC.equals((Object)v11)) {
                if (this.isCompactPath()) {
                    param1 = URIUtil.collapseDuplicateSlashes(param1);
                }
                if (!this.checkRequest(param1, param2, param4)) {
                    return;
                }
                if (param1.length() <= this.contextPath.length()) {
                    if (this.contextPath.length() == 1) {
                        param1 = "/";
                        v10 = "/";
                    } else {
                        param1 = "/";
                        v10 = null;
                    }
                } else {
                    if (this.contextPath.length() > 1) {
                        param1 = param1.substring(this.contextPath.length());
                    }
                    v10 = param1;
                }
            }
            if (this.classLoader != null) {
                v9 = Thread.currentThread();
                v8 = v9.getContextClassLoader();
                v9.setContextClassLoader(this.classLoader);
            }
        }
        try {
            v5 = param2.getContextPath();
            v6 = param2.getServletPath();
            v7 = param2.getPathInfo();
            param2.setRemoteAddress(this.scontext);
            CURRENT_CONTEXT.set(this.scontext);
            if (!DispatcherType.INCLUDE.equals((Object)v11) && param1.startsWith("/")) {
                param2.setHttpURI(this.getContextPathOrEmpty());
                param2.setCharacterEncodingName(null);
                param2.setPathInfo(v10);
            }
            if (v12 != this.scontext) {
                this.enterScope(param2, (Object)v11);
            }
            if (LOG.isDebugEnabled()) {
                LOG.debug("context={}|{}|{} @ {}", param2.getContextPath(), param2.getServletPath(), param2.getPathInfo(), this);
            }
            super.handleInvalidSession(param1, param2, param3, param4);
            if (v12 == this.scontext) return;
            this.exitScope(param2);
            if (this.classLoader != null && v9 != null) {
                v9.setContextClassLoader(v8);
            }
            param2.setRemoteAddress(v12);
            CURRENT_CONTEXT.set(v12);
            param2.setHttpURI(v5);
            param2.setCharacterEncodingName(v6);
            param2.setPathInfo(v7);
            return;
        }
        catch (Throwable v13) {
            if (v12 != this.scontext) {
                this.exitScope(param2);
                if (this.classLoader != null && v9 != null) {
                    v9.setContextClassLoader(v8);
                }
                param2.setRemoteAddress(v12);
                CURRENT_CONTEXT.set(v12);
                param2.setHttpURI(v5);
                param2.setCharacterEncodingName(v6);
                param2.setPathInfo(v7);
            }
            throw v13 instanceof RuntimeException ? (RuntimeException)v13 : new RuntimeException(v13);
        }
    }

    public void fireRequestInitialized(Request param1, HttpServletRequest param2) {
        if (!this.requestAttributeListeners.isEmpty()) {
            for (Object v4 : this.requestAttributeListeners) {
                param1.addListener((EventListener)v4);
            }
        }
        if (!this.requestListeners.isEmpty()) {
            ServletRequestEvent v3 = new ServletRequestEvent(this.scontext, param2);
            for (ServletRequestListener v5 : this.requestListeners) {
                v5.requestInitialized(v3);
            }
        }
    }

    public void fireRequestDestroyed(Request param1, HttpServletRequest param2) {
        if (!this.requestListeners.isEmpty()) {
            ServletRequestEvent v3 = new ServletRequestEvent(this.scontext, param2);
            int v4 = this.requestListeners.size();
            while (true) {
                int n = v4;
                v4 += -1;
                if (n <= 0) break;
                this.requestListeners.get(v4).requestDestroyed(v3);
            }
        }
        if (!this.requestAttributeListeners.isEmpty()) {
            int v3 = this.requestAttributeListeners.size();
            while (true) {
                int n = v3;
                v3 += -1;
                if (n <= 0) break;
                param1.removeListener(this.requestAttributeListeners.get(v3));
            }
        }
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void handleRequestedSession(String param1, Request param2, HttpServletRequest param3, HttpServletResponse param4) throws IOException, ServletException {
        boolean v6;
        block6: {
            block5: {
                DispatcherType v5 = param2.getDispatcherType();
                v6 = param2.isSecureFlag();
                try {
                    if (v6) {
                        this.fireRequestInitialized(param2, param3);
                    }
                    if (v5 == DispatcherType.REQUEST && this.isProtectedTarget(param1)) {
                        param2.setSecure(true);
                        param4.sendError(404);
                        break block5;
                    }
                }
                catch (Throwable v7) {
                    if (!v6) throw v7;
                    this.fireRequestDestroyed(param2, param3);
                    throw v7;
                }
                {
                    super.handleInvalidSession(param1, param2, param3, param4);
                    break block6;
                }
            }
            if (!v6) return;
            this.fireRequestDestroyed(param2, param3);
            return;
        }
        if (!v6) return;
        this.fireRequestDestroyed(param2, param3);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Lifted jumps to return sites
     */
    public void enterScope(Request param1, Object param2) {
        if (this.contextScopeListeners.isEmpty()) return;
        Iterator<ContextScopeListener> v3 = this.contextScopeListeners.iterator();
        while (v3.hasNext()) {
            ContextScopeListener v4 = v3.next();
            {
                v4.enterScope(this.scontext, param1, param2);
            }
        }
    }

    public void exitScope(Request param1) {
        if (!this.contextScopeListeners.isEmpty()) {
            int v2 = this.contextScopeListeners.size();
            while (true) {
                int n = v2;
                v2 += -1;
                if (n <= 0) break;
                try {
                    this.contextScopeListeners.get(v2).exitScope(this.scontext, param1);
                }
                catch (Throwable v3) {
                    LOG.debug(v3);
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
    public void runInContext(Request param1, Runnable param2) {
        Context v5;
        Thread v4;
        ClassLoader v3;
        block4: {
            v3 = null;
            v4 = null;
            v5 = CURRENT_CONTEXT.get();
            if (v5 == this.scontext) {
                param2.run();
                return;
            }
            try {
                CURRENT_CONTEXT.set(this.scontext);
                if (this.classLoader != null) {
                    v4 = Thread.currentThread();
                    v3 = v4.getContextClassLoader();
                    v4.setContextClassLoader(this.classLoader);
                }
                this.enterScope(param1, param2);
                param2.run();
                break block4;
            }
            catch (Throwable v6) {
                this.exitScope(param1);
                CURRENT_CONTEXT.set(v5);
                if (v3 != null) {
                    v4.setContextClassLoader(v3);
                }
                throw v6 instanceof RuntimeException ? (RuntimeException)v6 : new RuntimeException(v6);
            }
        }
        this.exitScope(param1);
        CURRENT_CONTEXT.set(v5);
        if (v3 == null) return;
        v4.setContextClassLoader(v3);
    }

    public void run(Runnable param1) {
        this.runInContext(null, param1);
    }

    public boolean isProtectedTarget(String param1) {
        if (param1 == null) return false;
        if (this.protectedTargets == null) {
            return false;
        }
        if (param1.startsWith("//")) {
            param1 = URIUtil.collapseDuplicateSlashes(param1);
        }
        String[] v2 = this.protectedTargets;
        int v3 = v2.length;
        int v4 = 0;
        while (v4 < v3) {
            String v5 = v2[v4];
            if (StringCache.equalsIgnoreCase(param1, v5)) {
                if (param1.length() == v5.length()) {
                    return true;
                }
                char v6 = param1.charAt(v5.length());
                if (v6 == '/') return true;
                if (v6 == '?') return true;
                if (v6 == '#') return true;
                if (v6 == ';') {
                    return true;
                }
            }
            ++v4;
        }
        return false;
    }

    public String[] getProtectedTargets() {
        if (this.protectedTargets == null) {
            return null;
        }
        return Arrays.copyOf(this.protectedTargets, this.protectedTargets.length);
    }

    @Override
    public void removeAttribute(String param1) {
        this.attributes.removeAttribute(param1);
    }

    @Override
    public void setAttribute(String param1, Object param2) {
        ContextHandler.this.getAttributes().setAttribute(param1, param2);
    }

    @Override
    public void clear() {
        this.attributes.clear();
    }

    public void setContextPath(String param1) {
        if (param1 == null) {
            throw new IllegalArgumentException("null contextPath");
        }
        if (param1.endsWith("/*")) {
            LOG.debug2(this + " contextPath ends with /*", new Object[0]);
            param1 = param1.substring(0, param1.length() - 2);
        } else if (param1.length() > 1 && param1.endsWith("/")) {
            LOG.debug2(this + " contextPath ends with /", new Object[0]);
            param1 = param1.substring(0, param1.length() - 1);
        }
        if (param1.length() == 0) {
            LOG.debug2("Empty contextPath", new Object[0]);
            param1 = "/";
        }
        this.contextPath = param1;
        this.encodedContextPath = URIUtil.encodePath(param1);
        if (this.getWebSocketHandler() != null && (this.getWebSocketHandler().isStarting() || this.getWebSocketHandler().isStarted())) {
            Class<ContextPathServlet> v2 = ContextPathServlet.class;
            FilterChainHandler[] v3 = this.getWebSocketHandler().getChildHandlersByClass(v2);
            if (v3 != null) {
                for (FilterChainHandler v6 : v3) {
                    ((ContextPathServlet)v2.cast(v6)).updateMapping();
                }
            }
        }
    }

    public AbstractResourceHandle getBaseResource() {
        if (this.baseResource == null) {
            return null;
        }
        return this.baseResource;
    }

    public OptionLookup getMimeTypes() {
        if (this.mimeTypes == null) {
            this.mimeTypes = new OptionLookup();
        }
        return this.mimeTypes;
    }

    @ManagedAttribute(value="Partial URIs of directory welcome files", readonly=true)
    public String[] getWelcomeFiles() {
        return this.welcomeFiles;
    }

    @ManagedAttribute(value="The error handler to use for the context")
    public ErrorHandler getErrorHandler0() {
        return this.errorHandler;
    }

    public void setErrorHandler0(ErrorHandler param1) {
        if (param1 != null) {
            param1.setServer(this.getWebSocketHandler());
        }
        this.updateBean(this.errorHandler, param1, true);
        this.errorHandler = param1;
    }

    @ManagedAttribute(value="The maximum content size")
    public int getMaxFormContentSize() {
        return this.maxFormContentSize;
    }

    public int getMaxFormKeys() {
        return this.maxFormKeys;
    }

    public boolean isCompactPath() {
        return this.compactPath;
    }

    @Override
    public String toString() {
        String v4;
        String[] v1 = this.getVirtualHosts();
        StringBuilder v2 = new StringBuilder();
        Package v3 = this.getClass().getPackage();
        if (v3 != null && (v4 = v3.getName()) != null && v4.length() > 0) {
            for (String v8 : v4.split("\\.")) {
                v2.append(v8.charAt(0)).append('.');
            }
        }
        v2.append(this.getClass().getSimpleName()).append('@').append(Integer.toString(this.hashCode(), 16));
        v2.append('{');
        if (this.getDisplayName() != null) {
            v2.append(this.getDisplayName()).append(',');
        }
        v2.append(this.getContextPath()).append(',').append(this.getBaseResource()).append(',').append((Object)this.availability.get());
        if (v1 != null && v1.length > 0) {
            v2.append(',').append(v1[0]);
        }
        v2.append('}');
        return v2.toString();
    }

    public String getLocaleEncoding(Locale param1) {
        if (this.localeEncodings == null) {
            return null;
        }
        String v2 = this.localeEncodings.get(param1.toString());
        if (v2 != null) return v2;
        return this.localeEncodings.get(param1.getLanguage());
    }

    public AbstractResourceHandle getResource(String param1) throws MalformedURLException {
        if (param1 == null) throw new MalformedURLException(param1);
        if (!param1.startsWith("/")) {
            throw new MalformedURLException(param1);
        }
        if (this.baseResource == null) {
            return null;
        }
        try {
            AbstractResourceHandle v2 = this.baseResource.resolveChild(param1);
            if (!this.checkAlias(param1, v2)) return null;
            return v2;
        }
        catch (Exception v2) {
            LOG.fatal(v2);
            return null;
        }
    }

    public boolean checkAlias(String param1, AbstractResourceHandle param2) {
        AliasCheck v4;
        if (!param2.isFilesystemOnly()) return true;
        if (LOG.isDebugEnabled()) {
            LOG.debug("Aliased resource: " + param2 + "~=" + param2.getBaseUri(), new Object[0]);
        }
        Iterator<AliasCheck> v3 = this.getAliasChecks().iterator();
        do {
            if (!v3.hasNext()) return false;
        } while (!(v4 = v3.next()).containsResource(param1, param2));
        if (!LOG.isDebugEnabled()) return true;
        LOG.debug("Aliased resource: " + param2 + " approved by " + v4, new Object[0]);
        return true;
    }

    public AbstractResourceHandle newResource(URL param1) throws IOException {
        return AbstractResourceHandle.fromUrl(param1);
    }

    public AbstractResourceHandle newResource(String param1) throws IOException {
        return AbstractResourceHandle.fromPath(param1);
    }

    public Set<String> getResourcePaths(String param1) {
        try {
            String[] v3;
            AbstractResourceHandle v2 = this.getResource(param1);
            if (v2 == null) return Collections.emptySet();
            if (!v2.exists()) return Collections.emptySet();
            if (!param1.endsWith("/")) {
                param1 = param1 + "/";
            }
            if ((v3 = v2.getPathSegments()) == null) return Collections.emptySet();
            HashSet<String> v4 = new HashSet<String>();
            int v5 = 0;
            while (true) {
                if (v5 >= v3.length) {
                    return v4;
                }
                v4.add(param1 + v3[v5]);
                ++v5;
            }
        }
        catch (Exception v2) {
            LOG.fatal(v2);
            return Collections.emptySet();
        }
    }

    private final String normalizeVirtualHost(String param1) {
        if (param1 == null) {
            return null;
        }
        int v2 = param1.indexOf(64);
        String v3 = null;
        if (v2 > 0) {
            param1 = param1.substring(0, v2);
            v3 = param1.substring(v2);
        }
        if (param1.endsWith(".")) {
            param1 = param1.substring(0, param1.length() - 1);
        }
        if (v3 != null) {
            param1 = param1 + v3;
        }
        return param1;
    }

    public void addAliasCheck(AliasCheck param1) {
        this.aliasChecks.add(param1);
        if (param1 instanceof LifeCycle) {
            this.addBean(param1);
            return;
        }
        this.addBean(param1);
    }

    private final boolean removeAliasCheck(AliasCheck param1) {
        boolean v2 = this.aliasChecks.remove(param1);
        if (v2) {
            this.removeBean(param1);
        }
        return v2;
    }

    public List<AliasCheck> getAliasChecks() {
        return new AliasCheckList();
    }

    public void clearAliasChecks() {
        this.aliasChecks.forEach(this::removeBean);
        this.aliasChecks.clear();
    }

    private class AliasCheckList
    extends java.util.AbstractList<AliasCheck> {
        private AliasCheckList() {
        }

        @Override
        public int size() {
            return ContextHandler.this.aliasChecks.size();
        }

        @Override
        public boolean isEmpty() {
            return ContextHandler.this.aliasChecks.isEmpty();
        }

        @Override
        public boolean contains(Object param1) {
            return ContextHandler.this.aliasChecks.contains(param1);
        }

        @Override
        public Iterator<AliasCheck> iterator() {
            return new Iterator<AliasCheck>(){
                private final Iterator<AliasCheck> delegate;
                {
                    this.delegate = ContextHandler.this.aliasChecks.iterator();
                }

                @Override
                public boolean hasNext() {
                    return this.delegate.hasNext();
                }

                @Override
                public AliasCheck next() {
                    return this.delegate.next();
                }

                @Override
                public void remove() {
                    throw new UnsupportedOperationException();
                }

                @Override
                public void forEachRemaining(Consumer<? super AliasCheck> param1) {
                    this.delegate.forEachRemaining(param1);
                }
            };
        }

        @Override
        public Object[] toArray() {
            return ContextHandler.this.aliasChecks.toArray();
        }

        @Override
        public <T> T[] toArray(T[] param1) {
            return ContextHandler.this.aliasChecks.toArray(param1);
        }

        public boolean add(AliasCheck param1) {
            ContextHandler.this.addAliasCheck(param1);
            return true;
        }

        @Override
        public boolean remove(Object param1) {
            return ContextHandler.this.removeAliasCheck((AliasCheck)param1);
        }

        @Override
        public boolean containsAll(Collection<?> param1) {
            return ContextHandler.this.aliasChecks.containsAll(param1);
        }

        @Override
        public boolean addAll(Collection<? extends AliasCheck> param1) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(int param1, Collection<? extends AliasCheck> param2) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(Collection<?> param1) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> param1) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            ContextHandler.this.clearAliasChecks();
        }

        public AliasCheck get(int param1) {
            return (AliasCheck)ContextHandler.this.aliasChecks.get(param1);
        }

        public AliasCheck set(int param1, AliasCheck param2) {
            throw new UnsupportedOperationException();
        }

        public void addAtIndex(int param1, AliasCheck param2) {
            throw new UnsupportedOperationException();
        }

        @Override
        public AliasCheck remove(int param1) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int indexOf(Object param1) {
            return ContextHandler.this.aliasChecks.indexOf(param1);
        }

        @Override
        public int lastIndexOf(Object param1) {
            return ContextHandler.this.aliasChecks.lastIndexOf(param1);
        }

        @Override
        public ListIterator<AliasCheck> listIterator() {
            return this.listIterator(0);
        }

        @Override
        public ListIterator<AliasCheck> listIterator(final int param1) {
            return new ListIterator<AliasCheck>(){
                private final ListIterator<AliasCheck> delegate;
                {
                    this.delegate = ContextHandler.this.aliasChecks.listIterator(param1);
                }

                @Override
                public boolean hasNext() {
                    return this.delegate.hasNext();
                }

                @Override
                public AliasCheck next() {
                    return this.delegate.next();
                }

                @Override
                public boolean hasPrevious() {
                    return this.delegate.hasPrevious();
                }

                @Override
                public AliasCheck previous() {
                    return this.delegate.previous();
                }

                @Override
                public int nextIndex() {
                    return this.delegate.nextIndex();
                }

                @Override
                public int previousIndex() {
                    return this.delegate.previousIndex();
                }

                @Override
                public void remove() {
                    throw new UnsupportedOperationException();
                }

                public void add(AliasCheck param12) {
                    throw new UnsupportedOperationException();
                }

                public void set(AliasCheck param12) {
                    throw new UnsupportedOperationException();
                }
            };
        }

        @Override
        public List<AliasCheck> subList(int param1, int param2) {
            throw new UnsupportedOperationException();
        }

    }

    private static class ClassLoaderSecurityManager
    extends SecurityManager {
        private ClassLoaderSecurityManager() {
        }

        public ClassLoader getClassLoaderAtDepth(int param1) {
            if (param1 < 0) {
                return null;
            }
            Class<?>[] v2 = this.getClassContext();
            if (v2.length <= param1) {
                return null;
            }
            return v2[param1].getClassLoader();
        }

    }

    public static interface ContextScopeListener
    extends EventListener {
        public void enterScope(Context var1, Request var2, Object var3);

        public void exitScope(Context var1, Request var2);
    }

    public static interface AliasCheck {
        public boolean containsResource(String var1, AbstractResourceHandle var2);
    }

    public static class ContextBase
    extends AttributesMap
    implements ServletContext {
        private int effectiveMajorVersion = 3;
        private int effectiveMinorVersion = 1;

        @Override
        public ServletContext getContext(String param1) {
            return null;
        }

        @Override
        public int getMajorVersion() {
            return 3;
        }

        @Override
        public String getMimeType(String param1) {
            return null;
        }

        @Override
        public int getMinorVersion() {
            return 1;
        }

        @Override
        public RequestDispatcher getNamedDispatcher(String param1) {
            return null;
        }

        @Override
        public RequestDispatcher getRequestDispatcher(String param1) {
            return null;
        }

        @Override
        public String getRealPath(String param1) {
            return null;
        }

        @Override
        public URL getResource(String param1) throws MalformedURLException {
            return null;
        }

        @Override
        public InputStream getResourceAsStream(String param1) {
            return null;
        }

        @Override
        public Set<String> getResourcePaths(String param1) {
            return null;
        }

        @Override
        public String getServerInfo() {
            return ContextHandler.getServerInfo();
        }

        @Override
        @Deprecated
        public Servlet getServlet(String param1) throws ServletException {
            return null;
        }

        @Override
        @Deprecated
        public Enumeration<String> getServletNames() {
            return Collections.enumeration(Collections.EMPTY_LIST);
        }

        @Override
        @Deprecated
        public Enumeration<Servlet> getServlets() {
            return Collections.enumeration(Collections.EMPTY_LIST);
        }

        public void log(Exception param1, String param2) {
            LOG.warnWithError(param2, param1);
        }

        public void log(String param1) {
            LOG.info(param1, new Object[0]);
        }

        public void log(String param1, Throwable param2) {
            LOG.warnWithError(param1, param2);
        }

        @Override
        public String getInitParameter(String param1) {
            return null;
        }

        @Override
        public Enumeration<String> getInitParameterNames() {
            return Collections.enumeration(Collections.EMPTY_LIST);
        }

        @Override
        public String getServletContextName() {
            return "No Context";
        }

        @Override
        public String getContextPath() {
            return null;
        }

        @Override
        public boolean setInitParameter(String param1, String param2) {
            return false;
        }

        @Override
        public FilterRegistration.Dynamic addFilter(String param1, Class<? extends Filter> param2) {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "addFilter(String, Class)");
            return null;
        }

        @Override
        public FilterRegistration.Dynamic addFilter(String param1, Filter param2) {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "addFilter(String, Filter)");
            return null;
        }

        @Override
        public FilterRegistration.Dynamic addFilter(String param1, String param2) {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "addFilter(String, String)");
            return null;
        }

        @Override
        public ServletRegistration.Dynamic addServlet(String param1, Class<? extends Servlet> param2) {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "addServlet(String, Class)");
            return null;
        }

        @Override
        public ServletRegistration.Dynamic addServlet(String param1, Servlet param2) {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "addServlet(String, Servlet)");
            return null;
        }

        @Override
        public ServletRegistration.Dynamic addServlet(String param1, String param2) {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "addServlet(String, String)");
            return null;
        }

        @Override
        public Set<SessionTrackingMode> getDefaultSessionTrackingModes() {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "getDefaultSessionTrackingModes()");
            return null;
        }

        @Override
        public Set<SessionTrackingMode> getEffectiveSessionTrackingModes() {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "getEffectiveSessionTrackingModes()");
            return null;
        }

        @Override
        public FilterRegistration getFilterRegistration(String param1) {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "getFilterRegistration(String)");
            return null;
        }

        @Override
        public Map<String, ? extends FilterRegistration> getFilterRegistrations() {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "getFilterRegistrations()");
            return null;
        }

        @Override
        public ServletRegistration getServletRegistration(String param1) {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "getServletRegistration(String)");
            return null;
        }

        @Override
        public Map<String, ? extends ServletRegistration> getServletRegistrations() {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "getServletRegistrations()");
            return null;
        }

        @Override
        public SessionCookieConfig getSessionCookieConfig() {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "getSessionCookieConfig()");
            return null;
        }

        @Override
        public void setSessionTrackingModes(Set<SessionTrackingMode> param1) {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "setSessionTrackingModes(Set<SessionTrackingMode>)");
        }

        @Override
        public void addListener(String param1) {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "addListener(String)");
        }

        @Override
        public <T extends EventListener> void addListener(T param1) {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "addListener(T)");
        }

        @Override
        public void addListener(Class<? extends EventListener> param1) {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "addListener(Class)");
        }

        public <T> T newInstance(Class<T> param1) throws ServletException {
            T t;
            try {
                t = param1.getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
            }
            catch (Exception v2) {
                throw new ServletException(v2);
            }
            return t;
        }

        @Override
        public <T extends EventListener> T createListener(Class<T> param1) throws ServletException {
            return (T)((EventListener)this.newInstance(param1));
        }

        @Override
        public <T extends Servlet> T createServlet(Class<T> param1) throws ServletException {
            return (T)((Servlet)this.newInstance(param1));
        }

        @Override
        public <T extends Filter> T createFilter(Class<T> param1) throws ServletException {
            return (T)((Filter)this.newInstance(param1));
        }

        @Override
        public ClassLoader getClassLoader() {
            return ContextHandler.class.getClassLoader();
        }

        @Override
        public int getEffectiveMajorVersion() {
            return this.effectiveMajorVersion;
        }

        @Override
        public int getEffectiveMinorVersion() {
            return this.effectiveMinorVersion;
        }

        @Override
        public JspConfigDescriptor getJspConfigDescriptor() {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "getJspConfigDescriptor()");
            return null;
        }

        @Override
        public void declareRoles(String ... param1) {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "declareRoles(String...)");
        }

        @Override
        public String getVirtualServerName() {
            return null;
        }
    }

    public class Context
    extends ContextBase {
        public boolean listenersEnabled = true;
        public boolean extendedListenerTypes = false;

        public ContextHandler getContextHandler() {
            return ContextHandler.this;
        }

        @Override
      public ServletContext getContext(String param1) {
         var v2 = new ArrayList();
         var v3 = ContextHandler.this.getWebSocketHandler().getChildHandlersByClass(ContextHandler.class);
         String v4 = null;

         for (Object v7 : v3) {
            if (v7 != null) {
               var v8 = (ContextHandler)v7;
               var v9 = v8.getContextPath();
               if (param1.equals(v9) || param1.startsWith(v9) && param1.charAt(v9.length()) == '/' || "/".equals(v9)) {
                  if (ContextHandler.this.getVirtualHosts() != null && ContextHandler.this.getVirtualHosts().length > 0) {
                     if (v8.getVirtualHosts() != null && v8.getVirtualHosts().length > 0) {
                        for (Object v13 : ContextHandler.this.getVirtualHosts()) {
                           for (Object v17 : v8.getVirtualHosts()) {
                              if (v13.equals(v17)) {
                                 if (v4 == null || v9.length() > v4.length()) {
                                    v2.clear();
                                    v4 = v9;
                                 }

                                 if (v4.equals(v9)) {
                                    v2.add(v8);
                                 }
                              }
                           }
                        }
                     }
                  } else {
                     if (v4 == null || v9.length() > v4.length()) {
                        v2.clear();
                        v4 = v9;
                     }

                     if (v4.equals(v9)) {
                        v2.add(v8);
                     }
                  }
               }
            }
         }

         if (v2.size() > 0) {
            return ((ContextHandler)v2.get(0)).scontext;
         } else {
            v4 = null;

            for (Object var21 : v3) {
               if (var21 != null) {
                  var var22 = (ContextHandler)var21;
                  var var23 = var22.getContextPath();
                  if (param1.equals(var23) || param1.startsWith(var23) && param1.charAt(var23.length()) == '/' || "/".equals(var23)) {
                     if (v4 == null || var23.length() > v4.length()) {
                        v2.clear();
                        v4 = var23;
                     }

                     if (v4.equals(var23)) {
                        v2.add(var22);
                     }
                  }
               }
            }

            return v2.size() > 0 ? ((ContextHandler)v2.get(0)).scontext : null;
         }
      }

        @Override
        public String getMimeType(String param1) {
            if (ContextHandler.this.mimeTypes == null) {
                return null;
            }
            return ContextHandler.this.mimeTypes.getDefaultString(param1);
        }

        @Override
        public RequestDispatcher getRequestDispatcher(String param1) {
            if (param1 == null) {
                return null;
            }
            if (!param1.startsWith("/")) {
                return null;
            }
            try {
                HttpUri v2 = new HttpUri(null, null, 0, param1);
                String v3 = v2.getParam();
                String v4 = this.getContextPath();
                if (v4 != null && v4.length() > 0) {
                    v2.setPath(URIUtil.addPaths(v4, v2.getPath()));
                }
                return new Dispatcher2(ContextHandler.this, v2, v3);
            }
            catch (Exception v2) {
                LOG.fatal(v2);
                return null;
            }
        }

        @Override
        public String getRealPath(String param1) {
            if ((param1 = URIUtil.canonicalizePath(param1)) == null) {
                return null;
            }
            if (param1.length() == 0) {
                param1 = "/";
            } else if (param1.charAt(0) != '/') {
                param1 = "/" + param1;
            }
            try {
                AbstractResourceHandle v2 = ContextHandler.this.getResource(param1);
                if (v2 == null) return null;
                File v3 = v2.getFile();
                if (v3 == null) return null;
                return v3.getCanonicalPath();
            }
            catch (Exception v2) {
                LOG.fatal(v2);
                return null;
            }
        }

        @Override
        public URL getResource(String param1) throws MalformedURLException {
            if ((param1 = URIUtil.canonicalizePath(param1)) == null) {
                return null;
            }
            AbstractResourceHandle v2 = ContextHandler.this.getResource(param1);
            if (v2 == null || !v2.exists()) {
                return null;
            }
            return v2.getUri().toURL();
        }

        /*
         * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         */
        @Override
        public InputStream getResourceAsStream(String param1) {
            try {
                URL v2 = this.getResource(param1);
                if (v2 == null) {
                    return null;
                }
                AbstractResourceHandle v3 = AbstractResourceHandle.fromUrl(v2);
                if (!v3.isDirectory()) return v3.openStream();
                return null;
            }
            catch (Exception v2) {
                LOG.fatal(v2);
                return null;
            }
        }

        @Override
        public Set<String> getResourcePaths(String param1) {
            if ((param1 = URIUtil.canonicalizePath(param1)) == null) {
                return null;
            }
            return ContextHandler.this.getResourcePaths(param1);
        }

        public void log(Exception param1, String param2) {
            ContextHandler.this.contextLogger.warnWithError(param2, param1);
        }

        public void log(String param1) {
            ContextHandler.this.contextLogger.info(param1, new Object[0]);
        }

        public void log(String param1, Throwable param2) {
            ContextHandler.this.contextLogger.warnWithError(param1, param2);
        }

        @Override
        public String getInitParameter(String param1) {
            return ContextHandler.this.getInitParameter(param1);
        }

        @Override
        public Enumeration<String> getInitParameterNames() {
            return ContextHandler.this.getInitParameterNames();
        }

        @Override
        public Object getAttribute(String param1) {
            var v2 = ContextHandler.this.getAttribute(param1);
            if (v2 == null) {
                v2 = super.getAttribute(param1);
            }
            return v2;
        }

        @Override
        public Enumeration<String> getAttributeNames() {
            HashSet<String> v1 = new HashSet<String>();
            Enumeration<String> v2 = super.getAttributeNames();
            while (v2.hasMoreElements()) {
                v1.add(v2.nextElement());
            }
            v2 = ContextHandler.this.attributes.getAttributeNames();
            while (v2.hasMoreElements()) {
                v1.add(v2.nextElement());
            }
            return Collections.enumeration(v1);
        }

        @Override
   public void setAttribute(String param1, Object param2) {
      ContextHandler.this.getAttributes().setAttribute(param1, param2);
   }

        @Override
        public void removeAttribute(String param1) {
            var v2 = super.getAttribute(param1);
            super.removeAttribute(param1);
            if (v2 != null && !ContextHandler.this.contextAttributeListeners.isEmpty()) {
                ServletContextAttributeEvent v3 = new ServletContextAttributeEvent(ContextHandler.this.scontext, param1, v2);
                for (ServletContextAttributeListener v5 : ContextHandler.this.contextAttributeListeners) {
                    v5.attributeRemoved(v3);
                }
            }
        }

        @Override
        public String getServletContextName() {
            String v1 = ContextHandler.this.getDisplayName();
            if (v1 == null) {
                v1 = ContextHandler.this.getContextPath();
            }
            return v1;
        }

        @Override
        public String getContextPath() {
            return ContextHandler.this.getContextPathOrEmpty();
        }

        @Override
        public String toString() {
            return "ServletContext@" + ContextHandler.this.toString();
        }

        @Override
        public boolean setInitParameter(String param1, String param2) {
            if (ContextHandler.this.getInitParameter(param1) != null) {
                return false;
            }
            ContextHandler.this.getInitParams().put(param1, param2);
            return true;
        }

        @Override
        public void addListener(String param1) {
            Class<?> clazz;
            if (!this.listenersEnabled) {
                throw new UnsupportedOperationException();
            }
            try {
                clazz = ContextHandler.this.classLoader == null ? ClassLoaderUtils.loadClass(param1) : ContextHandler.this.classLoader.loadClass(param1);
            }
            catch (ClassNotFoundException v2) {
                throw new IllegalArgumentException(v2);
            }
            try {
                EventListener v3 = (EventListener)clazz.getDeclaredConstructor().newInstance();
                ContextHandler.this.addEventListener(v3);
            }
            catch (ReflectiveOperationException v4) {
                throw new IllegalArgumentException(v4);
            }
        }

        @Override
        public <T extends EventListener> void addListener(T param1) {
            if (!this.listenersEnabled) {
                throw new UnsupportedOperationException();
            }
            this.checkListenerClass(param1.getClass());
            ContextHandler.this.addEventListener(param1);
            ContextHandler.this.addProgrammaticListener(param1);
        }

        @Override
        public void addListener(Class<? extends EventListener> param1) {
            if (!this.listenersEnabled) {
                throw new UnsupportedOperationException();
            }
            try {
                EventListener v2 = this.createListener(param1);
                this.addListener(v2);
                return;
            }
            catch (ServletException v2) {
                throw new IllegalArgumentException(v2);
            }
        }

        public void checkListenerClass(Class<? extends EventListener> param1) throws IllegalStateException {
            int v3;
            boolean v2 = false;
            int v4 = v3 = this.isExtendedListenerTypes() ? 0 : 1;
            while (true) {
                if (v4 >= SUPPORTED_LISTENERS.length) {
                    if (v2) return;
                    throw new IllegalArgumentException("Inappropriate listener class " + param1.getName());
                }
                if (SUPPORTED_LISTENERS[v4].isAssignableFrom(param1)) {
                    return;
                }
                ++v4;
            }
        }

        public boolean isExtendedListenerTypes() {
            return this.extendedListenerTypes;
        }

        @Override
        public ClassLoader getClassLoader() {
            if (!this.listenersEnabled) {
                throw new UnsupportedOperationException();
            }
            if (!ContextHandler.this.isInitialized()) {
                return ContextHandler.this.classLoader;
            }
            ClassLoaderSecurityManager v1 = AccessController.doPrivileged((java.security.PrivilegedAction<ClassLoaderSecurityManager>)(() -> new ClassLoaderSecurityManager()));
            ClassLoader v2 = v1.getClassLoaderAtDepth(2);
            boolean bl = true;
            do {
                if (!bl || (bl = false) || !true) {
                    v2 = v2.getParent();
                }
                if (v2 != null) continue;
                ((SecurityManager)null).checkPermission(new RuntimePermission("getClassLoader"));
                return ContextHandler.this.classLoader;
            } while (v2 != ContextHandler.this.classLoader);
            return ContextHandler.this.classLoader;
        }

        @Override
        public JspConfigDescriptor getJspConfigDescriptor() {
            LOG.debug2("Unimplemented {} - use org.eclipse.jetty.servlet.ServletContextHandler", "getJspConfigDescriptor()");
            return null;
        }

        @Override
        public void declareRoles(String ... param1) {
            if (!ContextHandler.this.isStarting()) {
                throw new IllegalStateException();
            }
            if (this.listenersEnabled) {
                return;
            }
            throw new UnsupportedOperationException();
        }

        public void setExtendedListenerTypes(boolean param1) {
            this.listenersEnabled = param1;
        }

        @Override
        public String getVirtualServerName() {
            String[] v1 = ContextHandler.this.getVirtualHosts();
            if (v1 != null && v1.length > 0) {
                return v1[0];
            }
            return null;
        }
    }

    public static enum Availability {
        STOPPED,
        STARTING,
        AVAILABLE,
        UNAVAILABLE,
        SHUTDOWN;

    }

    public static enum ContextStatus {
        NOTSET,
        INITIALIZED,
        DESTROYED;

    }

    public static OptionLookup accessMimeTypes(ContextHandler inst) {
        return inst.mimeTypes;
    }

    public static Logger accessLogger() {
        return LOG;
    }

    public static Logger accessContextLogger(ContextHandler inst) {
        return inst.contextLogger;
    }

    public static AttributesMap accessAttributes(ContextHandler inst) {
        return inst.attributes;
    }

    public static List accessContextAttributeListeners(ContextHandler inst) {
        return inst.contextAttributeListeners;
    }

    public static ClassLoader accessClassLoader(ContextHandler inst) {
        return inst.classLoader;
    }

    public static List accessAliasChecks(ContextHandler inst) {
        return inst.aliasChecks;
    }

    public static boolean accessRemoveAliasCheck(ContextHandler inst, ContextHandler.AliasCheck check) {
        return inst.removeAliasCheck(check);
    }
}
