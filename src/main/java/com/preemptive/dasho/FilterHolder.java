package com.preemptive.dasho;

import com.preemptive.dasho.AnnotationOrigin;
import com.preemptive.dasho.DumpRecord;
import com.preemptive.dasho.FilterMapping;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.ResourceLoader;
import com.preemptive.dasho.ServletHolder2;
import com.preemptive.dasho.TypeNameHelper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.Objects;
import javax.servlet.DispatcherType;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.FilterRegistration;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import org.eclipse.jetty.util.component.Dumpable;

public class FilterHolder
extends ServletHolder2<Filter> {
    private static final Logger logger = ResourceLoader.getLogger(FilterHolder.class);
    private transient Filter filter;
    private transient FilterConfigImpl config;
    private transient FilterRegistration.Dynamic registration;

    public FilterHolder() {
        this(AnnotationOrigin.EMBEDDED);
    }

    public FilterHolder(AnnotationOrigin param1) {
        super(param1);
    }

    @Override
    public void doStart() throws Exception {
        super.doStart();
        if (!Filter.class.isAssignableFrom(this.getBeanClass())) {
            String v1 = this.getBeanClass() + " is not a javax.servlet.Filter";
            this.doStop22();
            throw new IllegalStateException(v1);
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
   public void doStop() throws Exception {
      synchronized (this) {
         if (this.filter == null) {
            super.doStop();
            this.filter = (Filter)this.collectBeans();
            if (this.filter == null) {
               try {
                  var v2 = this.getBeans().getServletContext();
                  this.filter = v2 != null ? v2.createFilter(this.getBeanClass()) : (Filter)this.getBeanClass().getDeclaredConstructor().newInstance();
               } catch (ServletException var5) {
                  var v3 = var5.getRootCause();
                  if (v3 instanceof InstantiationException) {
                     throw (InstantiationException)v3;
                  }

                  if (v3 instanceof IllegalAccessException) {
                     throw (IllegalAccessException)v3;
                  }

                  throw var5;
               }
            }

            if (FilterHolder.FilterWrapperFactory.class.isInstance(this.filter)) {
                this.filter = ((FilterHolder.FilterWrapperFactory)this.filter).wrapFilter(this.filter);
            }
            this.config = new FilterHolder.FilterConfigImpl();
            if (logger.isDebugEnabled()) {
               logger.debug("Filter.init {}", this.filter);
            }

            this.filter.init(this.config);
         }
      }
   }

    @Override
    public void doStop22() throws Exception {
        super.doStop22();
        this.config = null;
        if (this.filter == null) return;
        try {
            FilterHolder filterHolder = this;
            filterHolder.setFilter(filterHolder.filter);
            return;
        }
        finally {
            this.filter = null;
        }
    }

    public void setFilter(Object param1) {
        if (param1 == null) {
            return;
        }
        Filter v2 = (Filter)param1;
        this.getBeans().addFilterInstance(v2);
        v2.destroy();
    }

    public synchronized void setFilterInstance(Filter param1) {
        this.setServlet(param1);
    }

    public Filter getFilter() {
        return this.filter;
    }

    public void doFilter(ServletRequest param1, ServletResponse param2, FilterChain param3) throws IOException, ServletException {
        if (!this.isAsyncSupported() && param1.isAsyncSupported()) {
            Request v4 = Request.wrapRequest(param1);
            Objects.requireNonNull(v4);
            v4.setAttributeIfAbsent(false, this);
            try {
                this.getFilter().doFilter(param1, param2, param3);
            }
            finally {
                v4.setAttributeIfAbsent(true, null);
            }
            return;
        }
        this.getFilter().doFilter(param1, param2, param3);
    }

    @Override
    public void dump(Appendable param1, String param2) throws IOException {
        if (this.getInitParameters().isEmpty()) {
            Dumpable.dump(param1, param2, this, this.filter == null ? this.getBeanClass() : this.filter);
            return;
        }
        Dumpable.dump(param1, param2, this, this.filter == null ? this.getBeanClass() : this.filter, new DumpRecord("initParams", this.getInitParameters().entrySet()));
    }

    @Override
    public String toString() {
        return String.format("%s==%s@%x{inst=%b,async=%b,src=%s}", this.getName(), this.toString(), this.hashCode(), this.filter != null, this.isAsyncSupported(), this.getBeansLock());
    }

    public FilterRegistration.Dynamic getRegistration() {
        if (this.registration == null) {
            this.registration = new FilterRegistrationImpl();
        }
        return this.registration;
    }

    public static interface FilterWrapperFactory {
        public Filter wrapFilter(Filter var1);
    }

    public class FilterConfigImpl
    extends ServletHolder2.ServletRegistrationImpl2
    implements FilterConfig {
        public FilterConfigImpl() {
            super();
        }

        @Override
        public java.util.Enumeration<String> getInitParameterNames() {
            return java.util.Collections.enumeration(FilterHolder.this.getInitParameters().keySet());
        }

        @Override
        public String getFilterName() {
            return FilterHolder.this.getName();
        }
    }

    protected class FilterRegistrationImpl
    extends ServletHolder2.DynamicRegistrationImpl
    implements FilterRegistration.Dynamic {
        public FilterRegistrationImpl() {
            super();
        }

        @Override
        public void addMappingForServletNames(EnumSet<DispatcherType> param1, boolean param2, String ... param3) {
            FilterHolder.this.doStop2();
            FilterMapping v4 = new FilterMapping();
            v4.setFilterHolder(FilterHolder.this);
            v4.setServletNames(param3);
            v4.setDispatchers(param1);
            if (param2) {
                FilterHolder.this.getBeans().addServlet(v4);
            } else {
                FilterHolder.this.getBeans().removeServlet(v4);
            }
        }

        @Override
        public void addMappingForUrlPatterns(EnumSet<DispatcherType> param1, boolean param2, String ... param3) {
            FilterHolder.this.doStop2();
            FilterMapping v4 = new FilterMapping();
            v4.setFilterHolder(FilterHolder.this);
            v4.setPathSpecs(param3);
            v4.setDispatchers(param1);
            if (param2) {
                FilterHolder.this.getBeans().addServlet(v4);
                return;
            }
            FilterHolder.this.getBeans().removeServlet(v4);
        }

        @Override
        public Collection<String> getServletNameMappings() {
            FilterMapping[] v1 = FilterHolder.this.getBeans().getServlets();
            ArrayList<String> v2 = new ArrayList<String>();
            int v3 = v1.length;
            int v4 = 0;
            while (v4 < v3) {
                String[] v6;
                FilterMapping v5 = v1[v4];
                if (v5.getFilterHolder() == FilterHolder.this && (v6 = v5.getServletNames()) != null && v6.length > 0) {
                    v2.addAll(Arrays.asList(v6));
                }
                ++v4;
            }
            return v2;
        }

        @Override
        public Collection<String> getUrlPatternMappings() {
            FilterMapping[] v1 = FilterHolder.this.getBeans().getServlets();
            ArrayList<String> v2 = new ArrayList<String>();
            int v3 = v1.length;
            int v4 = 0;
            while (v4 < v3) {
                FilterMapping v5 = v1[v4];
                if (v5.getFilterHolder() == FilterHolder.this) {
                    String[] v6 = v5.getPathSpecs();
                    v2.addAll(TypeNameHelper.arrayToList(v6));
                }
                ++v4;
            }
            return v2;
        }
    }
}

