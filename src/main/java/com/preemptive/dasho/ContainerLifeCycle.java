package com.preemptive.dasho;

import com.preemptive.dasho.AnnotationOrigin;
import com.preemptive.dasho.ClassLoaderUtils;
import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ServletContextHandler;
import com.preemptive.dasho.ServletContextHandler2;
import java.io.IOException;
import java.util.Iterator;
import java.util.function.BiFunction;
import javax.servlet.ServletContext;
import javax.servlet.UnavailableException;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.component.AbstractLifeCycle;
import org.eclipse.jetty.util.component.Dumpable;

public abstract class ContainerLifeCycle<T>
extends AbstractLifeCycle
implements Dumpable {
    private static final Logger beanFilter = ResourceLoader.getLogger(ContainerLifeCycle.class);
    private final AnnotationOrigin beans;
    private Class<? extends T> autoBeans;
    private String beanCompareOrder;
    private T beanAddOrder;
    private ServletContextHandler beanRemoveOrder;

    public ContainerLifeCycle(AnnotationOrigin param1) {
        this.beans = param1;
    }

    public AnnotationOrigin getBeansLock() {
        return this.beans;
    }

    public void doStop() throws Exception {
        if (!this.isStarted()) {
            throw new IllegalStateException("Not started: " + this);
        }
    }

    @Override
    public void doStart() throws Exception {
        block5: {
            block4: {
                if (this.autoBeans != null) break block4;
                if (this.beanCompareOrder == null) throw new UnavailableException("No class in holder " + this.toString());
                if (this.beanCompareOrder.equals("")) break block5;
            }
            if (this.autoBeans != null) return;
            try {
                this.autoBeans = ClassLoaderUtils.loadClass(this.beanCompareOrder);
                if (!beanFilter.isDebugEnabled()) return;
                beanFilter.debug("Holding {} from {}", this.autoBeans, this.autoBeans.getClassLoader());
                return;
            }
            catch (Exception v1) {
                beanFilter.debug(v1);
                throw new UnavailableException("Class loading error for holder " + this.toString());
            }
        }
        throw new UnavailableException("No class in holder " + this.toString());
    }

    @Override
    public void doStop22() throws Exception {
        if (this.beanAddOrder == null) {
            this.autoBeans = null;
        }
    }

    @Override
    @ManagedAttribute(value="Class Name", readonly=true)
    public String toString() {
        return this.beanCompareOrder;
    }

    public Class<? extends T> getBeanClass() {
        return this.autoBeans;
    }

    public ServletContextHandler getBeans() {
        return this.beanRemoveOrder;
    }

    public void addBeanContainer(ServletContextHandler param1) {
        this.beanRemoveOrder = param1;
    }

    public void addBeanByName(String param1) {
        this.beanCompareOrder = param1;
        this.autoBeans = null;
    }

    public void setServletClass(Class<? extends T> param1) {
        this.autoBeans = param1;
        if (param1 != null) {
            this.beanCompareOrder = param1.getName();
        }
    }

    public void doStop2() {
        ServletContext v1;
        if (this.beanRemoveOrder != null && (v1 = this.beanRemoveOrder.getServletContext()) instanceof ContextHandler.Context && ((ContextHandler.Context)v1).getContextHandler().isStarted()) {
            throw new IllegalStateException("Started");
        }
    }

    public synchronized void setServlet(T param1) {
        this.beanAddOrder = param1;
        if (param1 == null) {
            this.setServletClass(null);
            return;
        }
        this.setServletClass((Class<? extends T>)param1.getClass());
    }

    public synchronized T collectBeans() {
        return this.beanAddOrder;
    }

    public synchronized boolean containsBean() {
        if (this.beanAddOrder == null) return false;
        return true;
    }

    public <W> T updateBean(T param1, Class<W> param2, BiFunction<W, T, T> param3) {
        Object v6;
        T v4 = param1;
        ServletContextHandler2 v5 = this.getBeans().getSecurityHandler();
        if (v5 == null) {
            v6 = ContextHandler.getCurrentContext();
            v5 = (ServletContextHandler2)(v6 == null ? null : ((ContextHandler.Context)v6).getContextHandler());
        }
        if (v5 == null) {
            return v4;
        }
        Iterator<W> v8 = ((org.eclipse.jetty.util.component.ContainerLifeCycle)v5).getBeans(param2).iterator();
        while (v8.hasNext()) {
            W v9 = v8.next();
            v4 = param3.apply(v9, v4);
        }
        return v4;
    }

    public T removeBean(T param1) {
        var v2 = param1;
        while (v2 instanceof ManagedBean) {
            v2 = (T)((ManagedBean)v2).bridge$getServlet();
        }
        return v2;
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        Dumpable.dumpObject(param1, this);
    }

    public static interface ManagedBean<C> {
        public C bridge$getServlet();
    }
}

