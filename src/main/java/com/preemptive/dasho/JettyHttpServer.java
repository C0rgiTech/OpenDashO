package com.preemptive.dasho;

import com.preemptive.dasho.AsyncDispatchEvent;
import com.preemptive.dasho.AttributeContext;
import com.preemptive.dasho.ClassLoaderDumper;
import com.preemptive.dasho.Connector;
import com.preemptive.dasho.ErrorHandler;
import com.preemptive.dasho.HandlerWrapper;
import com.preemptive.dasho.HttpChannel;
import com.preemptive.dasho.HttpConfiguration;
import com.preemptive.dasho.HttpDateFormatter;
import com.preemptive.dasho.HttpFieldHeader;
import com.preemptive.dasho.HttpMessageGenerator;
import com.preemptive.dasho.HttpMethodName;
import com.preemptive.dasho.HttpResponse2;
import com.preemptive.dasho.HttpUri;
import com.preemptive.dasho.JettyRequestState;
import com.preemptive.dasho.JettyVersion;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MultipleExceptionsException;
import com.preemptive.dasho.ReentrantLockGuard;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.RequestResponseHandler;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ServerConnector;
import com.preemptive.dasho.SessionCache2;
import com.preemptive.dasho.SessionIdManager;
import com.preemptive.dasho.ShutdownMonitor;
import com.preemptive.dasho.ShutdownThread;
import com.preemptive.dasho.URIUtil;
import com.preemptive.dasho.Uptime;
import com.preemptive.dasho.ZipExtraField;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.http.HttpHeader;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.annotation.Name;
import org.eclipse.jetty.util.component.LifeCycle;
import org.eclipse.jetty.util.thread.QueuedThreadPool;
import org.eclipse.jetty.util.thread.ThreadPool;

@ManagedObject(value="Jetty HTTP Servlet server")
public class JettyHttpServer
extends HandlerWrapper
implements AttributeContext {
    private static final Logger LOG = ResourceLoader.getLogger(JettyHttpServer.class);
    private final SessionCache2 dateCache = new SessionCache2();
    private final ThreadPool threadPool;
    private final List<Connector> connectors = new CopyOnWriteArrayList<Connector>();
    private FilterChainHandler handler;
    private boolean dumpBeforeStop;
    private boolean sendServerVersion = false;
    private boolean sendDateHeader = false;
    private ErrorHandler stopTimeout;
    private RequestResponseHandler requestLog;
    private final ReentrantLockGuard statistics = new ReentrantLockGuard();
    private volatile RequestLogEntry stopping;

    public JettyHttpServer() {
        this((ThreadPool)null);
    }

    public JettyHttpServer(@Name(value="address") InetSocketAddress param1) {
        this((ThreadPool)null);
        ServerConnector v2 = new ServerConnector(this);
        v2.setHost(param1.getHostName());
        v2.setPort(param1.getPort());
        this.setConnectors(new Connector[]{v2});
    }

    public JettyHttpServer(@Name(value="threadpool") ThreadPool param1) {
        this.threadPool = param1 != null ? param1 : new QueuedThreadPool();
        this.addBean(this.threadPool);
        this.setServer(this);
    }

    public RequestResponseHandler getRequestLog() {
        return this.requestLog;
    }

    public void setRequestLog(ErrorHandler param1) {
        if (param1 instanceof ErrorHandler.ContentTypeNegotiator) {
            throw new IllegalArgumentException("ErrorPageMapper is applicable only to ContextHandler");
        }
        this.updateBean(this.stopTimeout, param1);
        this.stopTimeout = param1;
        if (param1 == null) return;
        param1.setServer(this);
    }

    @ManagedAttribute(value="version of this server")
    public static String getVersion() {
        return JettyVersion.buildNumber;
    }

    public boolean isDumpBeforeStop() {
        return this.dumpBeforeStop;
    }

    @Override
    public void setStopTimeout(long param1) {
        super.setStopTimeout(param1);
    }

    @ManagedAttribute(value="connectors for this server", readonly=true)
    public Connector[] getConnectors() {
        ArrayList<Connector> v1 = new ArrayList<Connector>(this.connectors);
        return v1.toArray(new Connector[v1.size()]);
    }

    public void setConnectors(Connector[] param1) {
        if (param1 != null) {
            int v3 = param1.length;
            for (int v4 = 0; v4 < v3; ++v4) {
                Connector v5 = param1[v4];
                if (v5.getServer() == this) continue;
                throw new IllegalArgumentException("Connector " + v5 + " cannot be shared among server " + v5.getServer() + " and server " + this);
            }
        }
        Object[] v2 = this.getConnectors();
        this.updateBeans(v2, param1);
        this.connectors.removeAll(Arrays.asList(v2));
        if (param1 == null) return;
        this.connectors.addAll(Arrays.asList(param1));
    }

    @ManagedAttribute(value="the server thread pool")
    public ThreadPool getThreadPool() {
        return this.threadPool;
    }

    @Override
    @ManagedAttribute(value="dump state to stderr after start")
    public boolean isStopping() {
        return this.sendServerVersion;
    }

    @Override
    @ManagedAttribute(value="dump state to stderr before stop")
    public boolean isStopped() {
        return this.sendDateHeader;
    }

    public HttpFieldHeader getServerField() {
        ReentrantLockGuard.LockHandle v6;
        long v3;
        long v1;
        block6: {
            RequestLogEntry v5;
            block5: {
                v1 = System.currentTimeMillis();
                v3 = v1 / 1000L;
                v5 = this.stopping;
                if (v5 != null) {
                    if (v5.timestamp == v3) return v5.field;
                }
                v6 = this.statistics.acquire();
                try {
                    v5 = this.stopping;
                    if (v5 != null && v5.timestamp == v3) break block5;
                    break block6;
                }
                catch (Throwable v7) {
                    if (v6 == null) throw v7;
                    try {
                        v6.close();
                    }
                    catch (Throwable v8) {
                        v7.addSuppressed(v8);
                    }
                    throw v7;
                }
            }
            if (v6 == null) return v5.field;
            v6.close();
            return v5.field;
        }
        ZipExtraField v7 = new ZipExtraField(HttpHeader.DATE, HttpDateFormatter.formatDate(v1));
        this.stopping = new RequestLogEntry(v3, v7);
        if (v6 == null) return v7;
        v6.close();
        return v7;
    }

    @Override
    public void doStart() throws Exception {
        if (this.stopTimeout == null) {
            this.stopTimeout = this.getBean(ErrorHandler.class);
        }
        if (this.stopTimeout == null) {
            this.setRequestLog(new ErrorHandler());
        }
        if (this.stopTimeout instanceof ErrorHandler.ContentTypeNegotiator) {
            LOG.debug2("ErrorPageMapper not supported for Server level Error Handling", new Object[0]);
        }
        this.stopTimeout.setServer(this);
        if (this.isDumpBeforeStop()) {
            ShutdownThread.register(this);
        }
        ShutdownMonitor.addLifeCyclesToInstance(this);
        ShutdownMonitor.getInstance().start();
        String v1 = JettyVersion.versionText;
        String v2 = JettyVersion.buildPropertiesPath;
        LOG.info("jetty-{}; built: {}; git: {}; jvm {}", JettyHttpServer.getVersion(), v2, v1, System.getProperty("java.runtime.version", System.getProperty("java.version")));
        if (!JettyVersion.timestamp) {
            LOG.debug2("THIS IS NOT A STABLE RELEASE! DO NOT USE IN PRODUCTION!", new Object[0]);
            LOG.debug2("Download a stable release from https://download.eclipse.org/jetty/", new Object[0]);
        }
        HttpMessageGenerator.setMethodName(HttpConfiguration.secureScheme);
        MultipleExceptionsException v3 = new MultipleExceptionsException();
        try {
            super.doStart();
        }
        catch (Throwable v4) {
            v3.addCause(v4);
        }
        if (v3.getCount() == 0) {
            for (Connector v5 : this.connectors) {
                try {
                    v5.start();
                }
                catch (Throwable v6) {
                    v3.addCause(v6);
                }
            }
        }
        if (this.isStopping()) {
            this.dump();
        }
        v3.printAll();
        LOG.info(String.format("Started @%dms", Uptime.currentUptime()), new Object[0]);
    }

    @Override
    public void addManagedLifeCycle(LifeCycle param1) throws Exception {
        if (!(param1 instanceof Connector)) {
            super.addManagedLifeCycle(param1);
        }
    }

    @Override
   public void doStop22() throws Exception {
      if (this.isStopped()) {
         this.dump();
      }

      if (LOG.isDebugEnabled()) {
         LOG.debug("doStop {}", this);
      }

      var v1 = new MultipleExceptionsException();

      try {
         List<java.util.concurrent.Future<java.lang.Void>> v2 = new ArrayList<java.util.concurrent.Future<java.lang.Void>>();

         for (Connector v4 : this.connectors) {
            v2.add(((CancellableTask)v4).startTask());
         }

         this.stopComponents(v2);
      } catch (Throwable var7) {
         v1.addCause(var7);
      }

      for (Connector var9 : this.connectors) {
         try {
            var9.stop();
         } catch (Throwable var6) {
            v1.addCause(var6);
         }
      }

      try {
         super.doStop22();
      } catch (Throwable var5) {
         v1.addCause(var5);
      }

      if (this.isDumpBeforeStop()) {
         ShutdownThread.unregister(this);
      }

      ShutdownMonitor.addLifeCycleToInstance(this);
      v1.printAll();
   }

    public void addConnector(HttpChannel param1) throws IOException, ServletException {
        String v2 = param1.getConnection().getPathInfo();
        Request v3 = param1.getConnection();
        HttpResponse2 v4 = param1.getParser();
        if (LOG.isDebugEnabled()) {
            LOG.debug("{} {} {} on {}", new Object[]{v3.getDispatcherType(), v3.getMethod(), v2, param1});
        }
        if (!HttpMethodName.MERGE.matchesIgnoreCase(v3.getMethod()) && !"*".equals(v2)) {
            this.handle(v2, v3, v3, v4);
        } else if (!HttpMethodName.MERGE.matchesIgnoreCase(v3.getMethod())) {
            v3.setSecure(true);
            v4.sendError(400);
        } else {
            this.handle(v3, v4);
            if (!v3.isInputAvailable()) {
                this.handle(v2, v3, v3, v4);
            }
        }
        if (!LOG.isDebugEnabled()) return;
        LOG.debug("handled={} async={} committed={} on {}", v3.isInputAvailable(), v3.isAsyncStarted(), v4.isCommitted(), param1);
    }

    public void handle(Request param1, HttpResponse2 param2) throws IOException {
    }

    public void removeConnector(HttpChannel param1) throws IOException, ServletException {
        JettyRequestState v2 = param1.getConnection().getAuthentication();
        AsyncDispatchEvent v3 = v2.getAsyncContextInternal();
        Request v4 = param1.getConnection();
        String v5 = v3.getDispatchPath();
        if (v5 != null) {
            javax.servlet.ServletContext v6 = v3.getServletContext();
            String v7 = v4.getQueryString();
            v4.setMethod(URIUtil.addPath(v6 == null ? null : v6.getContextPath(), v5));
            HttpUri v8 = v4.getUserIdentity();
            v4.setPathInfo(v8.getParam());
            if (v8.getQuery() != null) {
                v4.setAuthType(v7, v8.getQuery(), true);
            }
        }
        String v9 = v4.getPathInfo();
        HttpServletRequest v10 = Request.unwrapRequest(v3.getSuppliedRequest());
        HttpServletResponse v11 = HttpResponse2.unwrapHttpServletResponse(v3.getSuppliedResponse());
        if (LOG.isDebugEnabled()) {
            LOG.debug("{} {} {} on {}", new Object[]{v10.getDispatcherType(), v10.getMethod(), v9, param1});
        }
        this.handle(v9, v4, v10, v11);
        if (!LOG.isDebugEnabled()) return;
        LOG.debug("handledAsync={} async={} committed={} on {}", param1.getConnection().isInputAvailable(), v10.isAsyncStarted(), v11.isCommitted(), param1);
    }

    @Override
    public void dump() {
        try {
            this.getThreadPool().join();
        } catch (InterruptedException v1) {
            Thread.currentThread().interrupt();
        }
    }

    public FilterChainHandler getHandler() {
        return this.handler;
    }

    public void setHandler(FilterChainHandler param1) {
        this.updateBean(this.handler, param1);
        this.handler = param1;
    }

    @Override
    public void clear() {
        this.dateCache.clear();
    }

    @Override
    public Object getAttribute(String param1) {
        return this.dateCache.getAttribute(param1);
    }

    @Override
    public java.util.Enumeration<String> getAttributeNames() {
        return this.dateCache.getAttributeNames();
    }

    @Override
    public void removeAttribute(String param1) {
        this.dateCache.removeAttribute(param1);
    }

    @Override
    public void setAttribute(String param1, Object param2) {
        this.dateCache.setAttribute(param1, param2);
    }

    @Override
    public String toString() {
        return String.format("%s[%s]", super.toString(), JettyHttpServer.getVersion());
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        this.dumpObjects(param1, param2, new Object[]{new ClassLoaderDumper(this.getClass().getClassLoader())});
    }

    private static class RequestLogEntry {
        public final long timestamp;
        public final HttpFieldHeader field;

        public RequestLogEntry(long param1, HttpFieldHeader param3) {
            this.timestamp = param1;
            this.field = param3;
        }
    }
}

