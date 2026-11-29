package com.preemptive.dasho;

import com.preemptive.dasho.AnnotationOrigin;
import com.preemptive.dasho.ClassLoaderUtils;
import com.preemptive.dasho.ContainerLifeCycle;
import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.CredentialsProvider2;
import com.preemptive.dasho.DumpRecord;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MessageRecord;
import com.preemptive.dasho.MultiPartCleanerListener;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ServletHolder2;
import com.preemptive.dasho.ServletMapping;
import com.preemptive.dasho.SessionValueAccessor;
import com.preemptive.dasho.StringCache;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Stack;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import javax.servlet.GenericServlet;
import javax.servlet.MultipartConfigElement;
import javax.servlet.Servlet;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRegistration;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.ServletSecurityElement;
import javax.servlet.SingleThreadModel;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.ServletSecurity;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.Dumpable;

@ManagedObject(value="Servlet Holder")
public class ServletHolder
extends ServletHolder2<Servlet>
implements CredentialsProvider2.AuthScope,
Comparable<ServletHolder> {
    private static final Logger servletClass = ResourceLoader.getLogger(ServletHolder.class);
    private int initOrder = -1;
    private boolean unavailable = false;
    private Map<String, String> initParameters;
    private String name;
    private String jspFile;
    private ServletRegistration.Dynamic registration;
    private HolderState unavailableException;
    private volatile Servlet servlet;
    private ServletConfigAdapter config;
    private boolean initialized = true;

    public ServletHolder() {
        this(AnnotationOrigin.EMBEDDED);
    }

    public ServletHolder(AnnotationOrigin param1) {
        super(param1);
    }

    @Override
    public synchronized void setServlet(Servlet param1) {
        if (param1 == null || param1 instanceof SingleThreadModel) {
            throw new IllegalArgumentException();
        }
        this.setServlet(param1);
    }

    public void setInitOrder(int param1) {
        this.unavailable = param1 >= 0;
        this.initOrder = param1;
    }

    @Override
    public int compareTo(ServletHolder param1) {
        if (param1 == this) {
            return 0;
        }
        if (param1.initOrder < this.initOrder) {
            return 1;
        }
        if (param1.initOrder > this.initOrder) {
            return -1;
        }
        int v2 = this.toString() == null && param1.toString() == null ? 0 : (this.toString() == null ? -1 : (param1.toString() == null ? 1 : this.toString().compareTo(param1.toString())));
        if (v2 != 0) return v2;
        return this.getName().compareTo(param1.getScheme());
    }

    public boolean equals(Object param1) {
        return param1 instanceof ServletHolder && this.compareTo((ServletHolder)param1) == 0;
    }

    public int hashCode() {
        int n;
        if (this.getName() == null) {
            n = System.identityHashCode(this);
            return n;
        }
        n = this.getName().hashCode();
        return n;
    }

    private final void access$destroyInstance(ServletHolder param1) throws ServletException {
        if (this.servlet != null || this.collectBeans() != null) {
            throw new IllegalStateException();
        }
        this.addBeanByName(param1.toString());
        this.setServletClass(param1.getBeanClass());
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    @Override
    public void doStart() throws Exception {
        block12: {
            ServletHolder v2;
            block14: {
                block13: {
                    if (!this.initialized) {
                        return;
                    }
                    if (this.name == null) break block12;
                    ServletHolder servletHolder = this;
                    String v1 = servletHolder.getRunAsRole(servletHolder.name);
                    if (StringCache.isAscii(v1)) break block13;
                    if (servletClass.isDebugEnabled()) {
                        servletClass.debug("Checking for precompiled servlet {} for jsp {}", v1, this.name);
                    }
                    if ((v2 = this.getBeans().getFilterMapping(v1)) == null || v2.toString() == null) break block14;
                    if (servletClass.isDebugEnabled()) {
                        servletClass.debug("JSP file {} for {} mapped to Servlet {}", this.name, this.getName(), v2.toString());
                    }
                    this.access$destroyInstance(v2);
                    break block12;
                }
                servletClass.debug2("Bad jsp-file {} conversion to classname in holder {}", this.name, this.getName());
                break block12;
            }
            v2 = this.getBeans().getFilterMapping("jsp");
            if (v2 != null) {
                if (servletClass.isDebugEnabled()) {
                    servletClass.debug("JSP file {} for {} mapped to JspServlet class {}", this.name, this.getName(), v2.toString());
                }
                this.access$destroyInstance(v2);
                for (Map.Entry v4 : v2.getInitParameters().entrySet()) {
                    if (this.getInitParameters().containsKey(v4.getKey())) continue;
                    this.setInitParameter((String)v4.getKey(), (String)v4.getValue());
                }
                this.setInitParameter("jspFile", this.name);
            }
        }
        try {
            super.doStart();
        }
        catch (UnavailableException v1) {
            this.handleUnavailable(v1);
            if (this.getBeans().isStarting()) {
                servletClass.fatal(v1);
                return;
            }
            throw v1;
        }
        try {
            this.initialize();
        }
        catch (UnavailableException v1) {
            this.handleUnavailable(v1);
            if (!this.getBeans().isStarting()) {
                throw v1;
            }
            servletClass.fatal(v1);
            return;
        }
        this.clearInstance();
        this.config = new ServletConfigAdapter();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void doStop() throws Exception {
        ServletHolder v1 = this;
        synchronized (v1) {
            if (this.servlet != null) return;
            if (!this.unavailable) {
                if (!this.containsBean()) return;
            }
            super.doStop();
            this.checkServlet();
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public void doStop22() throws Exception {
        ServletHolder v1 = this;
        synchronized (v1) {
            Servlet v2 = this.servlet;
            if (v2 != null) {
                this.servlet = null;
                try {
                    this.setServletInstance(v2);
                }
                catch (Exception v3) {
                    servletClass.debug(v3);
                }
            }
            this.config = null;
            return;
        }
    }

    public void setServletInstance(Object param1) {
        if (param1 == null) {
            return;
        }
        Servlet v2 = (Servlet)param1;
        this.access$destroy(v2);
        v2.destroy();
    }

    private final void access$destroy(Servlet param1) {
        this.getBeans().addServletInstance((Servlet)param1);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public Servlet getServlet() throws ServletException {
        Servlet v1 = this.servlet;
        if (v1 != null) return v1;
        ServletHolder v2 = this;
        synchronized (v2) {
            if (this.servlet != null) return this.servlet;
            if (!this.isRunning()) return this.servlet;
            if (this.getBeanClass() == null) return this.servlet;
            this.checkServlet();
            return this.servlet;
        }
    }

    public Servlet newInstance() {
        return this.servlet;
    }

    public void initialize() throws UnavailableException {
        if (this.getBeanClass() == null || !Servlet.class.isAssignableFrom(this.getBeanClass())) {
            throw new UnavailableException("Servlet " + this.getBeanClass() + " is not a javax.servlet.Servlet");
        }
    }

    private final void clearInstance() {
        if (this.getBeanClass() == null) {
            return;
        }
        if (this.getBeanClass().getAnnotation(ServletSecurity.class) != null && !this.unavailable) {
            this.setInitOrder(Integer.MAX_VALUE);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private final Servlet handleUnavailable(UnavailableException param1) {
        ServletHolder v2 = this;
        synchronized (v2) {
            block4: {
                UnavailableException v3;
                block5: {
                    block3: {
                        if (!(this.servlet instanceof UnavailableServlet)) break block3;
                        v3 = ((UnavailableServlet)this.servlet).getUnavailableException();
                        if (v3 == param1) break block4;
                        break block5;
                    }
                    this.servlet = new UnavailableServlet(param1, this.servlet);
                    break block4;
                }
                v3.addSuppressed(param1);
            }
            return this.servlet;
        }
    }

    private final void reportError(final Throwable param1) {
        if (param1 instanceof UnavailableException) {
            this.handleUnavailable((UnavailableException)param1);
            return;
        }
        ServletContext v2 = this.getBeans().getServletContext();
        if (v2 == null) {
            servletClass.debugWithError("unavailable", param1);
        } else {
            v2.log("unavailable", param1);
        }
        UnavailableException v3 = new UnavailableException(String.valueOf(param1), -1);
        v3.initCause(param1);
        this.handleUnavailable(v3);
    }

    private final void checkServlet() throws ServletException {
        if (this.servlet != null) {
            throw new IllegalStateException("Servlet already initialised: " + this.servlet);
        }
        Servlet v1 = null;
        try {
            SessionValueAccessor v4333332;
            v1 = (Servlet)this.collectBeans();
            if (v1 == null) {
                v1 = this.getServletInstance();
            }
            if (v1 instanceof SingleThreadModel) {
                this.access$destroy(v1);
                v1 = new ServletChain();
            }
            if (this.config == null) {
                this.config = new ServletConfigAdapter();
            }
            if (this.jspFile != null && (v4333332 = this.getBeans().getContextScope()) != null) {
                MessageRecord v3 = v4333332.createVariable(this.jspFile);
                v1 = new ServletClassHolder(v1, v4333332, v3);
            }
            if (!this.isAsyncSupported()) {
                v1 = new EmptyServlet(v1);
            }
            if (this.isAsyncSupported()) {
                this.customize();
                this.registerErrorPages();
            } else if (this.name != null) {
                this.registerErrorPages();
            }
            this.checkUnavailable();
            if (servletClass.isDebugEnabled()) {
                servletClass.debug("Servlet.init {} for {}", this.servlet, this.getName());
            }
            try {
                v1.init(this.config);
                this.servlet = v1;
                return;
            }
            catch (UnavailableException v4333333) {
                this.servlet = new UnavailableServlet(v4333333, v1);
                return;
            }
        }
        catch (ServletException v4333332) {
            this.reportError(v4333332.getCause() == null ? v4333332 : v4333332.getCause());
            this.access$destroy(v1);
            throw v4333332;
        }
        catch (Exception v4333332) {
            this.reportError(v4333332);
            this.access$destroy(v1);
            throw new ServletException(this.toString(), v4333332);
        }
    }

    public void customize() throws Exception {
        Object v2;
        ContextHandler v1 = ContextHandler.getContext(this.getBeans().getServletContext());
        v1.setAttribute("org.apache.catalina.jsp_classpath", v1.getClassPath());
        if ("?".equals(this.getInitParameter("classpath"))) {
            v2 = v1.getClassPath();
            if (servletClass.isDebugEnabled()) {
                servletClass.debug("classpath=" + (String)v2, new Object[0]);
            }
            if (v2 != null) {
                this.setInitParameter("classpath", (String)v2);
            }
        }
        if (this.getInitParameter("scratchdir") == null) {
            File v3 = (File)this.getBeans().getServletContext().getAttribute("javax.servlet.context.tempdir");
            v2 = new File(v3, "jsp");
            this.setInitParameter("scratchdir", ((File)v2).getAbsolutePath());
        }
        if (((File)(v2 = new File(this.getInitParameter("scratchdir")))).exists() || ((File)v2).mkdir()) {
            return;
        }
        throw new IllegalStateException("Could not create JSP scratch directory");
    }

    public void checkUnavailable() throws Exception {
        if (((DynamicServletRegistration)this.getRegistration()).getMultipartConfig() != null) {
            ContextHandler v1;
            if (servletClass.isDebugEnabled()) {
                servletClass.debug("multipart cleanup listener added for {}", this);
            }
            if (!Arrays.asList((v1 = ContextHandler.getContext(this.getBeans().getServletContext())).getEventListeners()).contains(MultiPartCleanerListener.INSTANCE)) {
                v1.addEventListener(MultiPartCleanerListener.INSTANCE);
            }
        }
    }

    @Override
    public Map<String, String> getInitParameters() {
        return this.initParameters;
    }

    public void serviceWithContext(Request param1, ServletRequest param2, ServletResponse param3) throws ServletException, UnavailableException {
        MultipartConfigElement v4;
        this.getServlet();
        if (this.registration != null && (v4 = ((DynamicServletRegistration)this.registration).getMultipartConfig()) != null) {
            param1.setAttribute("org.eclipse.jetty.multipartConfig", v4);
        }
    }

    public void service(Request param1, ServletRequest param2, ServletResponse param3) throws ServletException, UnavailableException, IOException {
        try {
            Servlet v4 = this.newInstance();
            if (v4 == null) {
                throw new UnavailableException("Servlet Not Initialized");
            }
            v4.service(param2, param3);
        }
        catch (UnavailableException v4) {
            this.handleUnavailable(v4).service(param2, param3);
        }
    }

    @Override
    public boolean isAsyncSupported() {
        Servlet v1 = this.newInstance();
        Class<?> v2 = v1 == null ? this.getBeanClass() : v1.getClass();
        boolean bl = true;
        do {
            if (!bl || (bl = false) || !true) {
                v2 = v2.getSuperclass();
            }
            if (v2 != null) continue;
            return false;
        } while (!this.isUnavailable(v2.getName()));
        return true;
    }

    public boolean isUnavailable(String param1) {
        if (param1 == null) {
            return false;
        }
        return "org.apache.jasper.servlet.JspServlet".equals(param1);
    }

    private final void registerErrorPages() {
        block3: {
            if (this.unavailableException != null) return;
            try {
                ClassLoaderUtils.loadClass("org.apache.tomcat.InstanceManager");
                if (servletClass.isDebugEnabled()) {
                    servletClass.debug("Apache jasper detected", new Object[0]);
                }
                this.unavailableException = HolderState.APACHE;
                return;
            }
            catch (ClassNotFoundException classNotFoundException) {
                if (!servletClass.isDebugEnabled()) break block3;
                servletClass.debug("Other jasper detected", new Object[0]);
            }
        }
        this.unavailableException = HolderState.OTHER;
    }

    @Override
    public String getInitParameter(String param1) {
        if (StringCache.isAscii(param1)) {
            return "";
        }
        if ("/".equals(param1 = param1.trim())) {
            return "";
        }
        int v2 = param1.lastIndexOf(47);
        if (v2 == param1.length() - 1) {
            return "";
        }
        param1 = param1.substring(v2 + 1);
        try {
            Class v3 = ClassLoaderUtils.loadClass("org.apache.jasper.compiler.JspUtil");
            Method v4 = v3.getMethod("makeJavaIdentifier", String.class);
            return (String)v4.invoke(null, param1);
        }
        catch (Exception v3) {
            String v4 = StringCache.replaceChar(param1, '.', '_');
            if (!servletClass.isDebugEnabled()) return v4;
            servletClass.debug2("JspUtil.makeJavaIdentifier failed for jsp " + param1 + " using " + v4 + " instead", new Object[0]);
            servletClass.debug(v3);
            return v4;
        }
    }

    public String getInitParameterNames(String param1) {
        int v5;
        int v2;
        Exception v32x = null;
        block4: {
            if (param1 == null) {
                return "";
            }
            v2 = param1.lastIndexOf(47);
            if (v2 <= 0) {
                return "";
            }
            try {
                Method v4 = Class.forName("org.apache.jasper.compiler.JspUtil").getMethod("makeJavaPackage", String.class);
                return (String)v4.invoke(null, param1.substring(0, v2));
            }
            catch (Exception v32y) {
                v32x = v32y;
                v5 = 0;
                if ('/' != param1.charAt(0)) break block4;
                v5 = 1;
            }
        }
        String v4 = param1.substring(v5, v2).trim();
        v4 = ".".equals(v4 = StringCache.replaceChar(v4, '/', '.')) ? "" : v4;
        if (!servletClass.isDebugEnabled()) return v4;
        servletClass.debug2("JspUtil.makeJavaPackage failed for " + param1 + " using " + v4 + " instead", new Object[0]);
        servletClass.debug(v32x);
        return v4;
    }

    @Override
    public String getName() {
        String v1 = null;
        if (this.getBeans() != null && this.getBeans().getServletContext() != null) {
            v1 = this.getBeans().getServletContext().getInitParameter("org.eclipse.jetty.servlet.jspPackagePrefix");
        }
        if (v1 != null) return v1;
        return "org.apache.jsp";
    }

    public String getRunAsRole(String param1) {
        if (param1 == null) {
            return null;
        }
        String v2 = this.getInitParameter(param1);
        if (!StringCache.isAscii(v2)) {
            StringBuffer v3 = new StringBuffer();
            this.dump(v3, this.getName());
            this.dump(v3, this.getInitParameterNames(param1));
            this.dump(v3, v2);
            return v3.toString();
        }
        return null;
    }

    public void dump(StringBuffer param1, String param2) {
        if (StringCache.isAscii(param2)) {
            return;
        }
        if (param1.length() > 0) {
            param1.append(".");
        }
        param1.append(param2);
    }

    public ServletRegistration.Dynamic getRegistration() {
        if (this.registration == null) {
            this.registration = new DynamicServletRegistration();
        }
        return this.registration;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public Servlet getServletInstance() throws ServletException, IllegalAccessException, InstantiationException, NoSuchMethodException, InvocationTargetException {
        ServletContext v12 = this.getBeans().getServletContext();
        try {
            if (v12 == null) {
                return (Servlet)this.getBeanClass().getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);
            }
            return v12.createServlet(this.getBeanClass());
        }
        catch (ServletException v12x) {
            Throwable v2 = v12x.getRootCause();
            if (v2 instanceof InstantiationException) throw (InstantiationException)v2;
            if (v2 instanceof IllegalAccessException) throw (IllegalAccessException)v2;
            if (v2 instanceof NoSuchMethodException) throw (NoSuchMethodException)v2;
            if (v2 instanceof InvocationTargetException) throw (InvocationTargetException)v2;
            throw v12x;
        }
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        Object[] objectArray;
        if (this.getInitParameters().isEmpty()) {
            objectArray = new Object[1];
        } else {
            Dumpable.dump(param1, param2, this, this.servlet == null ? this.getBeanClass() : this.servlet, new DumpRecord("initParams", this.getInitParameters().entrySet()));
            return;
        }
        objectArray[0] = this.servlet == null ? this.getBeanClass() : this.servlet;
        Dumpable.dump(param1, param2, this, objectArray);
    }

    @Override
    public String toString() {
        return String.format("%s==%s@%x{jsp=%s,order=%d,inst=%b,async=%b,src=%s,%s}", this.getName(), this.toString(), this.hashCode(), this.name, this.initOrder, this.servlet != null, this.isAsyncSupported(), this.getBeansLock(), this.getState());
    }

    @Override
    public String getScheme() {
        return this.getName();
    }

    public static /* synthetic */ String access$setClassName(ServletHolder param0, String param1) {
        param0.jspFile = param1;
        return param1;
    }

    public static /* synthetic */ Servlet access$newInstance(ServletHolder param0, Servlet param1) {
        param0.servlet = param1;
        return param1;
    }

    private static class EmptyServlet
    extends WrappedServletBase {
        public EmptyServlet(Servlet param1) {
            super(param1);
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         */
        @Override
        public void service(ServletRequest param1, ServletResponse param2) throws ServletException, IOException {
            Request v3;
            block3: {
                if (!param1.isAsyncSupported()) {
                    this.getServlet().service(param1, param2);
                    return;
                }
                v3 = Request.wrapRequest(param1);
                try {
                    v3.setAttributeIfAbsent(false, this.toString());
                    this.getServlet().service(param1, param2);
                    break block3;
                }
                catch (Throwable v4) {
                    v3.setAttributeIfAbsent(true, null);
                    throw v4;
                }
            }
            v3.setAttributeIfAbsent(true, null);
        }
    }

    private static class ServletClassHolder
    extends WrappedServletBase {
        public final SessionValueAccessor servletClassRef;
        public final MessageRecord factory;

        public ServletClassHolder(Servlet param1, SessionValueAccessor param2, MessageRecord param3) {
            super(param1);
            this.servletClassRef = param2;
            this.factory = param3;
        }

        @Override
        public void init(ServletConfig param1) throws ServletException {
            SessionValueAccessor sessionValueAccessor = this.servletClassRef;
            var v2 = sessionValueAccessor.resolveValueForSession(sessionValueAccessor.getCurrentSubject(), this.factory);
            try {
                this.getServlet().init(param1);
                return;
            }
            finally {
                this.servletClassRef.clearValue(v2);
            }
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        @Override
        public void service(ServletRequest param1, ServletResponse param2) throws ServletException, IOException {
            SessionValueAccessor sessionValueAccessor = this.servletClassRef;
            var v3 = sessionValueAccessor.resolveValueForSession(sessionValueAccessor.getCurrentSubject(), this.factory);
            this.getServlet().service(param1, param2);
            this.servletClassRef.clearValue(v3);
        }

        @Override
        public void destroy() {
            SessionValueAccessor sessionValueAccessor = this.servletClassRef;
            var v1 = sessionValueAccessor.resolveValueForSession(sessionValueAccessor.getCurrentSubject(), this.factory);
            try {
                this.getServlet().destroy();
                this.servletClassRef.clearValue(v1);
                return;
            }
            catch (Throwable v2) {
                this.servletClassRef.clearValue(v1);
                throw v2;
            }
        }
    }

    public static class WrappedServletBase
    implements Servlet,
    ContainerLifeCycle.ManagedBean<Servlet> {
        private final Servlet INSTANCE;

        public WrappedServletBase(Servlet param1) {
            this.INSTANCE = Objects.requireNonNull(param1, "Servlet cannot be null");
        }

        public Servlet getServlet() {
            return this.INSTANCE;
        }

        @Override
        public Servlet bridge$getServlet() {
            return this.getServlet();
        }

        @Override
        public void init(ServletConfig param1) throws ServletException {
            this.INSTANCE.init(param1);
        }

        @Override
        public ServletConfig getServletConfig() {
            return this.INSTANCE.getServletConfig();
        }

        @Override
        public void service(ServletRequest param1, ServletResponse param2) throws ServletException, IOException {
            this.INSTANCE.service(param1, param2);
        }

        @Override
        public String getServletInfo() {
            return this.INSTANCE.getServletInfo();
        }

        @Override
        public void destroy() {
            this.INSTANCE.destroy();
        }

        public String toString() {
            return String.format("%s:%s", this.getClass().getSimpleName(), this.INSTANCE.toString());
        }
    }

    public static interface ServletDecorator {
        public Servlet decorate(Servlet var1);
    }

    private class UnavailableServlet
    extends WrappedServletBase {
        public final UnavailableException unavailableException;
        public final AtomicLong unavailableUntil;

        public UnavailableServlet(UnavailableException param2, Servlet param3) {
            super(param3 != null ? param3 : new GenericServlet(){

                @Override
                public void service(ServletRequest param1, ServletResponse param2) throws IOException {
                    ((HttpServletResponse)param2).sendError(404);
                }
            });
            this.unavailableException = param2;
            if (param2.isPermanent()) {
                this.unavailableUntil = null;
                return;
            }
            long v4 = System.nanoTime();
            while (true) {
                if (v4 != 0L) {
                    this.unavailableUntil = new AtomicLong(v4);
                    return;
                }
                v4 = System.nanoTime();
            }
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         */
        @Override
        public void service(ServletRequest param1, ServletResponse param2) throws ServletException, IOException {
            if (servletClass.isDebugEnabled()) {
                servletClass.debug("Unavailable {}", param1, this.unavailableException);
            }
            if (this.unavailableUntil == null) {
                ((HttpServletResponse)param2).sendError(404);
                return;
            }
            long v3 = this.unavailableUntil.get();
            if (v3 == 0L || System.nanoTime() - v3 < TimeUnit.SECONDS.toNanos(this.unavailableException.getUnavailableSeconds())) {
                ((HttpServletResponse)param2).sendError(503);
                return;
            }
            if (!this.unavailableUntil.compareAndSet(v3, 0L)) {
                ((HttpServletResponse)param2).sendError(503);
                return;
            }
            synchronized (this) {
                ServletHolder.access$newInstance(ServletHolder.this, this.getServlet());
            }
            Request v5 = Request.wrapRequest(param1);
            ServletHolder.this.serviceWithContext(v5, param1, param2);
            ServletHolder.this.service(v5, param1, param2);
        }

        public UnavailableException getUnavailableException() {
            return this.unavailableException;
        }
    }

    private class ServletChain
    implements Servlet {
        public Stack<Servlet> chain = new Stack();

        private ServletChain() {
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         */
        @Override
        public void destroy() {
            ServletChain v1 = this;
            synchronized (v1) {
                while (this.chain.size() > 0) {
                    try {
                        this.chain.pop().destroy();
                    }
                    catch (Exception v2) {
                        servletClass.debug(v2);
                    }
                }
                return;
            }
        }

        @Override
        public ServletConfig getServletConfig() {
            return ServletHolder.this.config;
        }

        @Override
        public String getServletInfo() {
            return null;
        }

        @Override
        public void init(ServletConfig param1) throws ServletException {
            ServletChain v2 = this;
            synchronized (v2) {
                if (this.chain.size() != 0) return;
                try {
                    Servlet v3 = ServletHolder.this.getServletInstance();
                    v3.init(param1);
                    this.chain.push(v3);
                }
                catch (Exception v3) {
                    throw new ServletException(v3);
                }
                return;
            }
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         * Enabled aggressive block sorting
         * Enabled unnecessary exception pruning
         * Enabled aggressive exception aggregation
         */
        @Override
        public void service(ServletRequest param1, ServletResponse param2) throws ServletException, IOException {
            Servlet v4;
            block16: {
                ServletChain v3 = this;
                synchronized (v3) {
                    if (this.chain.size() > 0) {
                        v4 = this.chain.pop();
                    } else {
                        try {
                            v4 = ServletHolder.this.getServletInstance();
                            v4.init(ServletHolder.this.config);
                        }
                        catch (ServletException v5) {
                            throw v5;
                        }
                        catch (Exception v5) {
                            throw new ServletException(v5);
                        }
                    }
                }
                try {
                    v4.service(param1, param2);
                    break block16;
                }
                catch (Throwable v8) {
                    synchronized (this) {
                        this.chain.push(v4);
                    }
                    throw v8;
                }
            }
            synchronized (this) {
                this.chain.push(v4);
                // ** MonitorExit[v3] (shouldn't be in output)
                return;
            }
        }

    }

    public class DynamicServletRegistration
    extends ServletHolder2.DynamicRegistrationImpl
    implements ServletRegistration.Dynamic {
        public MultipartConfigElement multipartConfig;

        public DynamicServletRegistration() {
            super();
        }

        @Override
        public Set<String> addMapping(String ... param1) {
            ServletHolder.this.doStop2();
            HashSet<String> v2 = null;
            int v4 = param1.length;
            int v5 = 0;
            boolean bl = true;
            while (true) {
                String v6;
                if (!bl || (bl = false) || !true) {
                    ++v5;
                }
                if (v5 < v4) {
                    v6 = param1[v5];
                    ServletMapping v7 = ServletHolder.this.getBeans().getServletMapping(v6);
                    if (v7 == null || v7.isDefault()) continue;
                    if (v2 == null) {
                        v2 = new HashSet<String>();
                    }
                } else {
                    if (v2 != null) {
                        return v2;
                    }
                    ServletMapping v3 = new ServletMapping(AnnotationOrigin.JAVAX_API);
                    v3.setServletName(ServletHolder.this.getName());
                    v3.setUrlPatterns(param1);
                    ServletHolder.this.getBeans().addServletMapping(v3);
                    return Collections.emptySet();
                }
                v2.add(v6);
            }
        }

        @Override
        public Collection<String> getMappings() {
            ServletMapping[] v1 = ServletHolder.this.getBeans().getServletMappings();
            ArrayList<String> v2 = new ArrayList<String>();
            if (v1 != null) {
                int v3 = v1.length;
                int v4 = 0;
                boolean bl = true;
                while (true) {
                    String[] v6;
                    if (!bl || (bl = false) || !true) {
                        ++v4;
                    }
                    if (v4 >= v3) break;
                    ServletMapping v5 = v1[v4];
                    if (!v5.getServletName().equals(this.getName()) || (v6 = v5.getUrlPatterns()) == null || v6.length <= 0) continue;
                    v2.addAll(Arrays.asList(v6));
                }
            }
            return v2;
        }

        @Override
        public String getRunAsRole() {
            return ServletHolder.this.jspFile;
        }

        @Override
        public void setLoadOnStartup(int param1) {
            ServletHolder.this.doStop2();
            ServletHolder.this.setInitOrder(param1);
        }

        @Override
        public void setMultipartConfig(MultipartConfigElement param1) {
            this.multipartConfig = param1;
        }

        public MultipartConfigElement getMultipartConfig() {
            return this.multipartConfig;
        }

        @Override
        public void setRunAsRole(String param1) {
            ServletHolder.access$setClassName(ServletHolder.this, param1);
        }

        @Override
        public Set<String> setServletSecurity(ServletSecurityElement param1) {
            return ServletHolder.this.getBeans().addServletSecurity(this, param1);
        }
    }

    protected class ServletConfigAdapter
    extends ServletHolder2.ServletRegistrationImpl2
    implements ServletConfig {
        public ServletConfigAdapter() {
            super();
        }

        @Override
        public String getServletName() {
            return ServletHolder.this.getName();
        }

        @Override
        public java.util.Enumeration<String> getInitParameterNames() {
            return java.util.Collections.enumeration(ServletHolder.this.getInitParameters().keySet());
        }
    }

    public static enum HolderState {
        APACHE,
        OTHER;

    }

    public static String access$getClassName(ServletHolder inst) {
        return inst.jspFile;
    }

    public static Logger access$getServletClass() {
        return servletClass;
    }

    public static ServletHolder.ServletConfigAdapter access$getConfig(ServletHolder inst) {
        return inst.config;
    }
}
