package com.preemptive.dasho;

import com.preemptive.dasho.AnnotationOrigin;
import com.preemptive.dasho.ArrayUtils;
import com.preemptive.dasho.AsyncRequestWrapper2;
import com.preemptive.dasho.Authentication;
import com.preemptive.dasho.ContainerLifeCycle;
import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.CredentialsProvider2;
import com.preemptive.dasho.DumpRecord;
import com.preemptive.dasho.EventListenerDispatcher;
import com.preemptive.dasho.FilterHolder;
import com.preemptive.dasho.FilterMapping;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MappedResource;
import com.preemptive.dasho.MappedResource2;
import com.preemptive.dasho.MultiValueMap;
import com.preemptive.dasho.MultipleExceptionsException;
import com.preemptive.dasho.NoOpHttpServletResponse;
import com.preemptive.dasho.PathMappings;
import com.preemptive.dasho.PathMatchInfo;
import com.preemptive.dasho.PathSpec;
import com.preemptive.dasho.PathSpec2;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.RequestScopeContext;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ServletContextHandler2;
import com.preemptive.dasho.ServletHolder;
import com.preemptive.dasho.ServletHolder2;
import com.preemptive.dasho.ServletMapping;
import com.preemptive.dasho.SessionValueAccessor;
import com.preemptive.dasho.URIUtil;
import java.io.IOException;
import java.lang.invoke.LambdaMetafactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.EventListener;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.servlet.DispatcherType;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.Servlet;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRegistration;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.ServletSecurityElement;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.Dumpable;
import org.eclipse.jetty.util.component.LifeCycle;

@ManagedObject(value="Servlet Handler")
public class ServletContextHandler
extends RequestScopeContext {
    private static final Logger LOG = ResourceLoader.getLogger(ServletContextHandler.class);
    private ServletContextHandler2 scontext;
    private ServletContext servletContext;
    private FilterHolder[] filters = new FilterHolder[0];
    private FilterMapping[] servlets;
    private int filterCount = -1;
    private int servletCount = -1;
    private boolean startup = true;
    private int listenersCount = 1024;
    private boolean securityEnabled = false;
    private boolean sessionsEnabled = true;
    private SessionValueAccessor scope;
    private boolean useIntrospection = false;
    private ServletHolder[] servletMappings = new ServletHolder[0];
    private ServletMapping[] listeners;
    private final Map<String, FilterHolder> attributes = new HashMap<String, FilterHolder>();
    private List<FilterMapping> roles;
    private MultiValueMap<FilterMapping> welcomeBuffer;
    private List<FilterMapping> decorators;
    private final Map<String, ServletHolder> initParameters = new HashMap<String, ServletHolder>();
    private PathMappings<ServletHolder> errorHandler;
    private EventListenerDispatcher[] eventListeners = new EventListenerDispatcher[0];
    private boolean sessionHandlerEnabled = false;
    public final ConcurrentMap<String, FilterChain>[] concurrentMaps = new ConcurrentMap[31];

    @Override
    public boolean isDumpable(Object param1) {
        return !(param1 instanceof ContainerLifeCycle) && !(param1 instanceof FilterMapping) && !(param1 instanceof ServletMapping);
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        this.dumpObjects(param1, param2, new Object[]{DumpRecord.withMessage("listeners " + this, this.eventListeners), DumpRecord.withMessage("filters " + this, this.filters), DumpRecord.withMessage("filterMappings " + this, this.servlets), DumpRecord.withMessage("servlets " + this, this.servletMappings), DumpRecord.withMessage("servletMappings " + this, this.listeners)});
    }

    @Override
    public synchronized void doStart() throws Exception {
        Authentication v2;
        ContextHandler.Context v1 = ContextHandler.getCurrentContext();
        this.servletContext = v1 == null ? new ContextHandler.ContextBase() : v1;
        this.scontext = (ServletContextHandler2)(v1 == null ? null : v1.getContextHandler());
        if (this.scontext != null && (v2 = (Authentication)this.scontext.getBean(Authentication.class)) != null) {
            this.scope = v2.getAttributes();
        }
        this.clear();
        this.destroyContext();
        if (this.getServletMapping("/") == null && this.isAvailable()) {
            if (LOG.isDebugEnabled()) {
                LOG.debug("Adding Default404Servlet to {}", this);
            }
            this.createFilterMappingForClass(DefaultServlet.class, "/");
            this.destroyContext();
            this.getServletMapping("/").setDefault(true);
        }
        if (this.isStopped()) {
            this.concurrentMaps[1] = new ConcurrentHashMap<String, FilterChain>();
            this.concurrentMaps[2] = new ConcurrentHashMap<String, FilterChain>();
            this.concurrentMaps[4] = new ConcurrentHashMap<String, FilterChain>();
            this.concurrentMaps[8] = new ConcurrentHashMap<String, FilterChain>();
            this.concurrentMaps[16] = new ConcurrentHashMap<String, FilterChain>();
        }
        if (this.scontext == null) {
            this.stopContext();
        }
        super.doStart();
    }

    public boolean isAvailable() {
        return this.sessionsEnabled;
    }

    @Override
    public void addManagedLifeCycle(LifeCycle param1) throws Exception {
        if (!(param1 instanceof ServletHolder2)) {
            super.addManagedLifeCycle(param1);
        }
    }

    @Override
    public void removeManagedLifeCycle(LifeCycle param1) throws Exception {
        if (!(param1 instanceof ServletHolder2)) {
            super.removeManagedLifeCycle(param1);
        }
    }

    /*
     * Exception decompiling
     */
    @Override
   public synchronized void doStop22() throws Exception {
      super.doStop22();
      List<FilterHolder> v1 = new ArrayList<FilterHolder>();
      List<FilterMapping> v2 = ArrayUtils.asList(this.servlets);
      if (this.filters != null) {
         int v3 = this.filters.length;

         while (true) {
            int var10000 = v3;
            v3 += -1;
            if (var10000 <= 0) {
               break;
            }

            try {
               this.filters[v3].stop();
            } catch (Exception var13) {
               LOG.warnWithError("EXCEPTION ", var13);
            }

            if (this.filters[v3].getBeansLock() != AnnotationOrigin.EMBEDDED) {
               this.attributes.remove(this.filters[v3].getName());
               Iterator<FilterMapping> v4 = v2.listIterator();

               while (v4.hasNext()) {
                  FilterMapping v5 = v4.next();
                  if (v5.getFilterName().equals(this.filters[v3].getName())) {
                     v4.remove();
                  }
               }
            } else {
               v1.add(this.filters[v3]);
            }
         }
      }

      FilterHolder[] var15 = v1.toArray(new FilterHolder[0]);
      this.updateBeans(this.filters, var15);
      this.filters = var15;
      FilterMapping[] var16 = v2.toArray(new FilterMapping[0]);
      this.updateBeans(this.servlets, var16);
      this.servlets = var16;
      this.servletCount = this.servlets.length == 0 ? -1 : this.servlets.length - 1;
      this.filterCount = -1;
      List<ServletHolder> var17 = new ArrayList<ServletHolder>();
      List<ServletMapping> v6 = ArrayUtils.asList(this.listeners);
      if (this.servletMappings != null) {
         int v7 = this.servletMappings.length;

         while (true) {
            int var22 = v7;
            v7 += -1;
            if (var22 <= 0) {
               break;
            }

            try {
               this.servletMappings[v7].stop();
            } catch (Exception var12) {
               LOG.warnWithError("EXCEPTION ", var12);
            }

            if (this.servletMappings[v7].getBeansLock() != AnnotationOrigin.EMBEDDED) {
               this.initParameters.remove(this.servletMappings[v7].getName());
               Iterator<ServletMapping> v8 = v6.listIterator();

               while (v8.hasNext()) {
                  ServletMapping v9 = v8.next();
                  if (v9.getServletName().equals(this.servletMappings[v7].getName())) {
                     v8.remove();
                  }
               }
            } else {
               var17.add(this.servletMappings[v7]);
            }
         }
      }

      ServletHolder[] var18 = var17.toArray(new ServletHolder[0]);
      this.updateBeans(this.servletMappings, var18);
      this.servletMappings = var18;
      ServletMapping[] var19 = v6.toArray(new ServletMapping[0]);
      this.updateBeans(this.listeners, var19);
      this.listeners = var19;
      if (this.scontext != null) {
         this.scontext.stopContextListeners();
      }

      List<EventListenerDispatcher> var20 = new ArrayList<EventListenerDispatcher>();
      if (this.eventListeners != null) {
         int v10 = this.eventListeners.length;

         while (true) {
            int var23 = v10;
            v10 += -1;
            if (var23 <= 0) {
               break;
            }

            try {
               this.eventListeners[v10].stop();
            } catch (Exception var14) {
               LOG.warnWithError("EXCEPTION ", var14);
            }

            if (this.eventListeners[v10].getBeansLock() == AnnotationOrigin.EMBEDDED) {
               var20.add(this.eventListeners[v10]);
            }
         }
      }

      EventListenerDispatcher[] var21 = var20.toArray(new EventListenerDispatcher[0]);
      this.updateBeans(this.eventListeners, var21);
      this.eventListeners = var21;
      this.roles = null;
      this.welcomeBuffer = null;
      this.errorHandler = null;
      this.sessionHandlerEnabled = false;
   }

    public SessionValueAccessor getContextScope() {
        return this.scope;
    }

    @ManagedAttribute(value="filters", readonly=true)
    public FilterMapping[] getServlets() {
        return this.servlets;
    }

    @ManagedAttribute(value="filters", readonly=true)
    public FilterHolder[] getFilters() {
        return this.filters;
    }

    public ServletContext getServletContext() {
        return this.servletContext;
    }

    public ServletContextHandler2 getSecurityHandler() {
        return this.scontext;
    }

    @ManagedAttribute(value="mappings of servlets", readonly=true)
    public ServletMapping[] getServletMappings() {
        return this.listeners;
    }

   public ServletMapping getServletMapping(String param1) {
      if (param1 != null && this.listeners != null) {
         ServletMapping v2 = null;

         for (int v3 = 0; v3 < this.listeners.length && v2 == null; v3++) {
            var v4 = this.listeners[v3];
            if (v4.getUrlPatterns() != null) {
               for (Object v8 : v4.getUrlPatterns()) {
                  if (param1.equals(v8)) {
                     v2 = v4;
                     break;
                  }
               }
            }
         }

         return v2;
      } else {
         return null;
      }
   }

    @ManagedAttribute(value="servlets", readonly=true)
    public ServletHolder[] getFilterMappings() {
        return this.servletMappings;
    }

    public ServletHolder getFilterMapping(String param1) {
        return this.initParameters.get(param1);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void handleInvalidSession(String param1, Request param2, HttpServletRequest param3, HttpServletResponse param4) throws IOException, ServletException {
        CredentialsProvider2.AuthScope v9;
        DispatcherType v7;
        String v6;
        String v5;
        block9: {
            v5 = param2.getServletPath();
            v6 = param2.getPathInfo();
            v7 = param2.getDispatcherType();
            ServletHolder v8 = null;
            v9 = null;
            MappedResource2<ServletHolder> v10 = this.getResource(param1);
            if (v10 != null) {
                v8 = v10.getResource();
                if (v10.getPathSpec() != null) {
                    String v11 = v10.getPathMatch();
                    String v12 = v10.getPathInfo();
                    if (DispatcherType.INCLUDE.equals((Object)v7)) {
                        param2.setAttribute("javax.servlet.include.servlet_path", v11);
                        param2.setAttribute("javax.servlet.include.path_info", v12);
                    } else {
                        param2.setCharacterEncodingName(v11);
                        param2.setPathInfo(v12);
                    }
                }
            }
            if (LOG.isDebugEnabled()) {
                LOG.debug("servlet {}|{}|{} -> {}", param2.getContextPath(), param2.getServletPath(), param2.getPathInfo(), v8);
            }
            try {
                v9 = param2.getRolePrincipal();
                param2.setPrincipal(v8);
                super.handleInvalidSession(param1, param2, param3, param4);
            } catch (Throwable v13) {
                if (v9 != null) {
                    param2.setPrincipal(v9);
                }
                param2.setCharacterEncodingName(v5);
                param2.setPathInfo(v6);
                throw v13;
            }
        }
        if (v9 != null) {
            param2.setPrincipal(v9);
        }
        if (DispatcherType.INCLUDE.equals((Object)v7)) return;
        param2.setCharacterEncodingName(v5);
        param2.setPathInfo(v6);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void handleRequestedSession(String param1, Request param2, HttpServletRequest param3, HttpServletResponse param4) throws IOException, ServletException {
        Throwable v93 = null;
        ServletHolder v5;
        block10: {
            block9: {
                ServletResponse v8;
                FilterChain v6;
                block8: {
                    v5 = (ServletHolder)param2.getRolePrincipal();
                    v6 = null;
                    if (v5 != null && this.servlets != null && this.servlets.length > 0) {
                        v6 = this.getFilterChain(param2, param1.startsWith("/") ? param1 : null, v5);
                    }
                    if (LOG.isDebugEnabled()) {
                        LOG.debug("chain={}", v6);
                    }
                    try {
                        if (v5 != null) break block8;
                        this.handleTarget(param2, param3, param4);
                        break block9;
                    }
                    catch (Throwable v92) {
                        break block10;
                    }
                }
                ServletRequest v7 = param3;
                if (v7 instanceof AsyncRequestWrapper2) {
                    v7 = ((AsyncRequestWrapper2)v7).getRequest();
                }
                if ((v8 = param4) instanceof NoOpHttpServletResponse) {
                    v8 = ((NoOpHttpServletResponse)v8).getResponse();
                }
                v5.serviceWithContext(param2, v7, v8);
                if (v6 != null) {
                    v6.doFilter(v7, v8);
                } else {
                    v5.service(param2, v7, v8);
                }
            }
            if (v5 == null) return;
            param2.setSecure(true);
            return;
        }
        if (v5 == null) {
            if (v93 instanceof RuntimeException) throw (RuntimeException)v93;
            if (v93 instanceof Error) throw (Error)v93;
            throw new ServletException(v93);
        }
        param2.setSecure(true);
        if (v93 instanceof RuntimeException) throw (RuntimeException)v93;
        if (v93 instanceof Error) throw (Error)v93;
        throw new ServletException(v93);
    }

    public MappedResource2<ServletHolder> getResource(String param1) {
        if (param1.startsWith("/")) {
            if (this.errorHandler == null) {
                return null;
            }
            return this.errorHandler.getMatch(param1);
        }
        ServletHolder v2 = this.initParameters.get(param1);
        if (v2 != null) {
            return new MappedResource2<ServletHolder>(v2, null, PathMatchInfo.EMPTY);
        }
        return null;
    }

    @Deprecated
    public MappedResource<ServletHolder> getResourceHolder(String param1) {
        MappedResource2<ServletHolder> v2 = this.getResource(param1);
        return new MappedResource<ServletHolder>(v2.getPathSpec(), v2.getResource());
    }

   public FilterChain getFilterChain(Request param1, String param2, ServletHolder param3) {
      Objects.requireNonNull(param3);
      String v4 = param2 == null ? param3.getName() : param2;
      int v5 = FilterMapping.getDispatcherBit(param1.getDispatcherType());
      if (this.startup) {
         var v6 = this.concurrentMaps[v5].get(v4);
         if (v6 != null) {
            return v6;
         }
      }

      FilterChain var10 = null;
      if (this.welcomeBuffer != null && !this.welcomeBuffer.isEmpty()) {
         if (this.decorators != null) {
            for (FilterMapping v8 : this.decorators) {
               var10 = this.wrapFilterChain(v8.getFilterHolder(), (FilterChain)(var10 == null ? new ServletContextHandler.NextServletChain(param3) : var10));
            }
         }

         List<FilterMapping> var11 = this.welcomeBuffer.getList(param3.getName());
         if (var11 != null) {
            for (FilterMapping v9 : var11) {
               if (v9.hasDispatcher(v5)) {
                  var10 = this.wrapFilterChain(v9.getFilterHolder(), (FilterChain)(var10 == null ? new ServletContextHandler.NextServletChain(param3) : var10));
               }
            }
         }
      }

      if (param2 != null && this.roles != null) {
         for (FilterMapping var15 : this.roles) {
            if (var15.matchesPathSpec(param2, v5)) {
               var10 = this.wrapFilterChain(var15.getFilterHolder(), (FilterChain)(var10 == null ? new ServletContextHandler.NextServletChain(param3) : var10));
            }
         }
      }

      if (this.startup) {
         var var13 = this.concurrentMaps[v5];
         if (this.listenersCount > 0 && var13.size() >= this.listenersCount) {
            LOG.debug("{} flushed filter chain cache for {}", this, param1.getDispatcherType());
            var13.clear();
         }

         var10 = var10 == null ? new ServletContextHandler.NextServletChain(param3) : var10;
         LOG.debug("{} cached filter chain for {}: {}", this, param1.getDispatcherType(), var10);
         var13.put(v4, var10);
      }

      return (FilterChain)var10;
   }

    public FilterChain wrapFilterChain(FilterHolder param1, FilterChain param2) {
        return new NextFilterChain(param1, param2);
    }

    public void startContext() {
        if (this.concurrentMaps[1] != null) {
            this.concurrentMaps[1].clear();
            this.concurrentMaps[2].clear();
            this.concurrentMaps[4].clear();
            this.concurrentMaps[8].clear();
            this.concurrentMaps[16].clear();
        }
    }

    @Override
    public boolean isStarted() {
        return this.useIntrospection;
    }

    @Override
    public boolean isStarting() {
        return this.securityEnabled;
    }

    public void stopContext() throws Exception {
        MultipleExceptionsException v1 = new MultipleExceptionsException();
        Consumer<ContainerLifeCycle> v2 = param1 -> {
            try {
                if (!param1.isStarted()) {
                    param1.start();
                    param1.doStop();
                }
            }
            catch (Throwable v33) {
                LOG.debugThrowableMessage("EXCEPTION ", v33);
                v1.addCause(v33);
            }
        };
        Arrays.stream(this.eventListeners).forEach(v2);
        if (this.scontext != null) {
            this.scontext.startContextListeners();
        }
        this.sessionHandlerEnabled = true;
        Stream.concat(Arrays.stream(this.filters), Arrays.stream(this.servletMappings).sorted()).forEach(v2);
        v1.printAll();
    }

    @Override
    public boolean isStopping() {
        return this.sessionHandlerEnabled;
    }

   public void addEventListeners(ContainerLifeCycle<?>[] param1) {
      for (ContainerLifeCycle<?> v5 : param1) {
         v5.addBeanContainer(this);
         if (this.isStopping()) {
            try {
               if (!v5.isStarted()) {
                  v5.start();
                  v5.doStop();
               }
            } catch (Exception var7) {
               throw new RuntimeException(var7);
            }
         }
      }
   }

    @Override
    public boolean isStopped() {
        return this.startup;
    }

    public void addListener(EventListenerDispatcher param1) {
        if (param1 != null) {
            this.setListeners(ArrayUtils.appendTyped(this.getListeners(), param1, EventListenerDispatcher.class));
        }
    }

    public EventListenerDispatcher[] getListeners() {
        return this.eventListeners;
    }

    public void setListeners(EventListenerDispatcher[] param1) {
        if (param1 != null) {
            this.addEventListeners(param1);
        }
        this.updateBeans(this.eventListeners, param1);
        this.eventListeners = param1;
    }

    public EventListenerDispatcher createListener(AnnotationOrigin param1) {
        return new EventListenerDispatcher(param1);
    }

    public ServletHolder createFilterMapping(AnnotationOrigin param1) {
        return new ServletHolder(param1);
    }

    public ServletHolder createFilterMappingForClass(Class<? extends Servlet> param1, String param2) {
        ServletHolder v3 = this.createFilterMapping(AnnotationOrigin.EMBEDDED);
        v3.setServletClass(param1);
        this.addFilterMapping(v3, param2);
        return v3;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void addFilterMapping(ServletHolder param1, String param2) {
        Objects.requireNonNull(param1);
        ServletHolder[] v3 = this.getFilterMappings();
        try {
            synchronized (this) {
                if (!this.isFilterMappingUsed(param1)) {
                    this.setFilterMappings(ArrayUtils.appendTyped(v3, param1, ServletHolder.class));
                }
            }
        }
        catch (RuntimeException v42) {
            this.setFilterMappings(v3);
            throw v42;
        }
        ServletMapping v44 = new ServletMapping();
        v44.setServletName(param1.getName());
        v44.setUrlPattern(param2);
        this.setServletMappings((ServletMapping[])ArrayUtils.appendTyped(this.getServletMappings(), v44, ServletMapping.class));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void removeFilterMapping(ServletHolder param1) {
        if (param1 == null) {
            return;
        }
        ServletContextHandler v2 = this;
        synchronized (v2) {
            if (this.isFilterMappingUsed(param1)) return;
            ServletContextHandler servletContextHandler = this;
            servletContextHandler.setFilterMappings(ArrayUtils.appendTyped(servletContextHandler.getFilterMappings(), param1, ServletHolder.class));
            return;
        }
    }

    public void addServletMapping(ServletMapping param1) {
        this.setServletMappings(ArrayUtils.appendTyped(this.getServletMappings(), param1, ServletMapping.class));
    }

    public Set<String> addServletSecurity(ServletRegistration.Dynamic param1, ServletSecurityElement param2) {
        if (this.scontext != null) {
            return this.scontext.addServletSecurity(param1, param2);
        }
        return Collections.emptySet();
    }

    public FilterHolder createFilterHolder(AnnotationOrigin param1) {
        return new FilterHolder(param1);
    }

    public FilterHolder getFilterHolder(String param1) {
        return this.attributes.get(param1);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void addFilterMappingForHolder(FilterHolder param1, String param2, EnumSet<DispatcherType> param3) {
        Objects.requireNonNull(param1);
        FilterHolder[] v4 = this.getFilters();
        try {
            Dumpable v5 = this;
            synchronized (v5) {
                if (!this.isFilterMapped(param1)) {
                    this.setFilters(ArrayUtils.appendTyped(v4, param1, FilterHolder.class));
                }
            }
            v5 = new FilterMapping();
            ((FilterMapping)v5).setFilterName(param1.getName());
            ((FilterMapping)v5).addServletName(param2);
            ((FilterMapping)v5).setDispatchers(param3);
            this.addServlet((FilterMapping)v5);
            return;
        }
        catch (Throwable v5) {
            this.setFilters(v4);
            throw v5;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public void removeFilter(FilterHolder param1) {
        if (param1 == null) {
            return;
        }
        synchronized (this) {
            if (this.isFilterMapped(param1)) return;
            ServletContextHandler servletContextHandler = this;
            servletContextHandler.setFilters(ArrayUtils.appendTyped(servletContextHandler.getFilters(), param1, FilterHolder.class));
            // ** MonitorExit[v2] (shouldn't be in output)
            return;
        }
    }

    public void addServlet(FilterMapping param1) {
        AnnotationOrigin v2;
        if (param1 == null) return;
        AnnotationOrigin annotationOrigin = v2 = param1.getFilterHolder() == null ? null : param1.getFilterHolder().getBeansLock();
        FilterMapping[] v3 = this.getServlets();
        if (v3 == null || v3.length == 0) {
            this.setServlets(this.insertServlet(param1, 0, false));
            if (v2 != AnnotationOrigin.JAVAX_API) return;
            this.servletCount = 0;
            return;
        }
        if (v2 == AnnotationOrigin.JAVAX_API) {
            this.setServlets(this.insertServlet(param1, v3.length - 1, false));
            if (this.servletCount >= 0) return;
            this.servletCount = this.getServlets().length - 1;
            return;
        }
        if (this.servletCount < 0) {
            this.setServlets(this.insertServlet(param1, v3.length - 1, false));
            return;
        }
        FilterMapping[] v4 = this.insertServlet(param1, this.servletCount, true);
        ++this.servletCount;
        this.setServlets(v4);
    }

    public void removeServlet(FilterMapping param1) {
        AnnotationOrigin v2;
        if (param1 == null) return;
        AnnotationOrigin annotationOrigin = v2 = param1.getFilterHolder() == null ? null : param1.getFilterHolder().getBeansLock();
        FilterMapping[] v3 = this.getServlets();
        if (v3 == null || v3.length == 0) {
            this.setServlets(this.insertServlet(param1, 0, false));
            if (v2 != AnnotationOrigin.JAVAX_API) return;
            this.filterCount = 0;
            return;
        }
        if (v2 == AnnotationOrigin.JAVAX_API) {
            if (this.filterCount < 0) {
                this.filterCount = 0;
                FilterMapping[] v4 = this.insertServlet(param1, 0, true);
                this.setServlets(v4);
            } else {
                FilterMapping[] v4 = this.insertServlet(param1, this.filterCount, false);
                ++this.filterCount;
                this.setServlets(v4);
            }
        } else {
            FilterMapping[] v4 = this.insertServlet(param1, 0, true);
            this.setServlets(v4);
        }
        if (this.servletCount < 0) return;
        ++this.servletCount;
    }

    public FilterMapping[] insertServlet(FilterMapping param1, int param2, boolean param3) {
        if (param2 < 0) {
            throw new IllegalArgumentException("FilterMapping insertion pos < 0");
        }
        FilterMapping[] v4 = this.getServlets();
        if (v4 != null && v4.length != 0) {
            FilterMapping[] v5 = new FilterMapping[v4.length + 1];
            if (param3) {
                System.arraycopy(v4, 0, v5, 0, param2);
                v5[param2] = param1;
                System.arraycopy(v4, param2, v5, param2 + 1, v4.length - param2);
                return v5;
            }
            System.arraycopy(v4, 0, v5, 0, param2 + 1);
            v5[param2 + 1] = param1;
            if (v4.length <= param2 + 1) return v5;
            System.arraycopy(v4, param2 + 1, v5, param2 + 2, v4.length - (param2 + 1));
            return v5;
        }
        return new FilterMapping[]{param1};
    }

    public synchronized void clear() {
        this.attributes.clear();
        if (this.filters != null) {
            for (ServletHolder2 servletHolder2 : this.filters) {
                this.attributes.put(servletHolder2.getName(), (FilterHolder)servletHolder2);
                servletHolder2.addBeanContainer(this);
            }
        }
        this.initParameters.clear();
        if (this.servletMappings != null) {
            for (ServletHolder2 servletHolder2 : this.servletMappings) {
                this.initParameters.put(servletHolder2.getName(), (ServletHolder)servletHolder2);
                servletHolder2.addBeanContainer(this);
            }
        }
    }

    public PathSpec2 getInitParameter(String param1) {
        return new PathSpec(param1);
    }

   public void destroyContext() {
      if (this.servlets == null) {
         this.roles = null;
         this.welcomeBuffer = null;
         this.decorators = Collections.emptyList();
      } else {
         this.roles = new ArrayList<FilterMapping>();
         this.welcomeBuffer = new MultiValueMap<FilterMapping>();

         for (FilterMapping v4 : this.servlets) {
            FilterHolder v5 = this.attributes.get(v4.getFilterName());
            if (v5 == null) {
               throw new IllegalStateException("No filter named " + v4.getFilterName());
            }

            v4.setFilterHolder(v5);
            if (v4.getPathSpecs() != null) {
               this.roles.add(v4);
            }

            if (v4.getServletNames() != null) {
               for (String v10 : v4.getServletNames()) {
                  if (v10 != null) {
                     this.welcomeBuffer.add(v10, v4);
                  }
               }
            }
         }

         for (Map.Entry<String, List<FilterMapping>> var16 : this.welcomeBuffer.entrySet()) {
            Collections.reverse(var16.getValue());
         }

         Collections.reverse(this.roles);
         this.decorators = this.welcomeBuffer.getList("*");
         if (this.decorators != null) {
            Collections.reverse(this.decorators);
         }
      }

      if (this.listeners == null) {
         this.errorHandler = null;
      } else {
         PathMappings var14 = new PathMappings();
         HashMap<String, List<ServletMapping>> var17 = new HashMap<String, List<ServletMapping>>();

         for (ServletMapping var24 : this.listeners) {
            String[] v7 = var24.getUrlPatterns();
            if (v7 != null) {
               for (String v11 : v7) {
                  List<ServletMapping> v12 = var17.computeIfAbsent(v11, param0 -> new ArrayList());
                  v12.add(var24);
               }
            }
         }

         for (String var21 : var17.keySet()) {
            List<ServletMapping> var23 = var17.get(var21);
            ServletMapping var25 = null;

            for (ServletMapping var27 : var23) {
               ServletHolder var29 = this.initParameters.get(var27.getServletName());
               if (var29 == null) {
                  throw new IllegalStateException("No such servlet: " + var27.getServletName());
               }

               if (var29.isInitialized()) {
                  if (var25 == null) {
                     var25 = var27;
                  } else if (var25.isDefault()) {
                     var25 = var27;
                  } else if (this.isStarted()) {
                     if (LOG.isDebugEnabled()) {
                        LOG.debug("Multiple servlets map to path {}: {} and {}, choosing {}", var21, var25.getServletName(), var27.getServletName(), var27);
                     }
                     var25 = var27;
                  } else if (!var27.isDefault()) {
                     ServletHolder var31 = this.initParameters.get(var25.getServletName());
                     throw new IllegalStateException(
                        "Multiple servlets map to path " + var21 + ": " + var31.getName() + "[mapped:" + var25.getOrigin() + "]," + var27.getServletName() + "[mapped:" + var27.getOrigin() + "]"
                     );
                  }
               }
            }

            if (var25 == null) {
               throw new IllegalStateException("No acceptable servlet mappings for " + var21);
            }

            if (LOG.isDebugEnabled()) {
               LOG.debug("Path={}[{}] mapped to servlet={}[{}]", var21, var25.getOrigin(), var25.getServletName(), this.initParameters.get(var25.getServletName()).getName());
            }

            var14.addMapping(this.getInitParameter(var21), this.initParameters.get(var25.getServletName()));
         }

         this.errorHandler = var14;
      }

      int var15 = this.concurrentMaps.length;
      while (true) {
         int var10000 = var15;
         var15 += -1;
         if (var10000 <= 0) {
            if (LOG.isDebugEnabled()) {
               LOG.debug("filterNameMap=" + this.attributes);
               LOG.debug("pathFilters=" + this.roles);
               LOG.debug("servletFilterMap=" + this.welcomeBuffer);
               LOG.debug("servletPathMap=" + this.errorHandler);
               LOG.debug("servletNameMap=" + this.initParameters);
            }

            return;
         }

         if (this.concurrentMaps[var15] != null) {
            this.concurrentMaps[var15].clear();
         }
      }
   }

    public void handleTarget(Request param1, HttpServletRequest param2, HttpServletResponse param3) throws IOException, ServletException {
        if (LOG.isDebugEnabled()) {
            LOG.debug("Not Found {}", param2.getRequestURI());
        }
        if (this.getHandler() != null) {
            super.handleInvalidSession(URIUtil.addPaths(param2.getServletPath(), param2.getPathInfo()), param1, param2, param3);
        }
    }

    public synchronized boolean isFilterMapped(FilterHolder param1) {
        if (this.filters == null) {
            return false;
        }
        FilterHolder[] v2 = this.filters;
        int v3 = v2.length;
        int v4 = 0;
        while (v4 < v3) {
            FilterHolder v5 = v2[v4];
            if (v5 == param1) {
                return true;
            }
            ++v4;
        }
        return false;
    }

    public synchronized boolean isFilterMappingUsed(ServletHolder param1) {
        block3: {
            ServletHolder v5;
            if (this.servletMappings == null) {
                return false;
            }
            ServletHolder[] v2 = this.servletMappings;
            int v3 = v2.length;
            int v4 = 0;
            boolean bl = true;
            do {
                if (!bl || (bl = false) || !true) {
                    boolean bl2 = false;
                    boolean v6 = bl2;
                    if (v6) break block3;
                    ++v4;
                }
                if (v4 < v3) continue;
                return false;
            } while ((v5 = v2[v4]) != param1);
            return true;
        }
        return true;
    }

    public void setServlets(FilterMapping[] param1) {
        this.updateBeans(this.servlets, param1);
        this.servlets = param1;
        if (this.isRunning()) {
            this.destroyContext();
        }
        this.startContext();
    }

    public synchronized void setFilters(FilterHolder[] param1) {
        if (param1 != null) {
            this.addEventListeners(param1);
        }
        this.updateBeans(this.filters, param1);
        this.filters = param1;
        this.clear();
        this.startContext();
    }

    public void setServletMappings(ServletMapping[] param1) {
        this.updateBeans(this.listeners, param1);
        this.listeners = param1;
        if (this.isRunning()) {
            this.destroyContext();
        }
        this.startContext();
    }

    public synchronized void setFilterMappings(ServletHolder[] param1) {
        if (param1 != null) {
            this.addEventListeners(param1);
        }
        this.updateBeans(this.servletMappings, param1);
        this.servletMappings = param1;
        this.clear();
        this.startContext();
    }

    public final void addServletInstance(Servlet param1) {
        if (this.scontext != null) {
            this.scontext.addServletInstanceDirect(param1);
        }
    }

    public final void addFilterInstance(Filter param1) {
        if (this.scontext != null) {
            this.scontext.addFilter(param1);
        }
    }

    public final void addEventListener(EventListener param1) {
        if (this.scontext != null) {
            this.scontext.registerEventListener(param1);
        }
    }

    private static /* synthetic */ List getRoles(String param0) {
        return new ArrayList();
    }

    public static class NextServletChain
    implements FilterChain {
        private final ServletHolder mapping;

        public NextServletChain(ServletHolder param1) {
            Objects.requireNonNull(param1);
            this.mapping = param1;
        }

        @Override
        public void doFilter(ServletRequest param1, ServletResponse param2) throws IOException, ServletException {
            Request v3 = Request.wrapRequest(param1);
            Objects.requireNonNull(v3);
            this.mapping.service(v3, param1, param2);
        }

        public String toString() {
            return String.format("ChainEnd@%x(%s)", this.hashCode(), this.mapping);
        }
    }

    public static class NextFilterChain
    implements FilterChain {
        private final FilterHolder holder;
        private final FilterChain next;

        public NextFilterChain(FilterHolder param1, FilterChain param2) {
            this.holder = param1;
            this.next = param2;
        }

        @Override
        public void doFilter(ServletRequest param1, ServletResponse param2) throws IOException, ServletException {
            this.holder.doFilter(param1, param2, this.next);
        }

        public String toString() {
            return String.format("Chain@%x(%s)->%s", this.hashCode(), this.holder, this.next);
        }
    }

    public static class DefaultServlet
    extends HttpServlet {
        @Override
        public void doGet(HttpServletRequest param1, HttpServletResponse param2) throws ServletException, IOException {
            param2.sendError(404);
        }
    }
}

