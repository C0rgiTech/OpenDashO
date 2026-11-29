package com.preemptive.dasho;

import com.preemptive.dasho.AnnotationOrigin;
import com.preemptive.dasho.ContainerLifeCycle;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.ResourceLoader;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import javax.servlet.Registration;
import javax.servlet.ServletContext;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;

@ManagedObject(value="Holder - a container for servlets and the like")
public abstract class ServletHolder2<T>
extends ContainerLifeCycle<T> {
    private static final Logger LOG = ResourceLoader.getLogger(ServletHolder2.class);
    private final Map<String, String> initParameters = new HashMap<String, String>(3);
    private boolean asyncSupported;
    private String name;

   public ServletHolder2(AnnotationOrigin param1) {
      super(param1);
      switch (this.getBeansLock().getKind()) {
         case JAVAX_API:
         case DESCRIPTOR:
         case ANNOTATION:
            this.asyncSupported = false;
            break;
         default:
            this.asyncSupported = true;
      }
   }

    public String getInitParameter(String param1) {
        if (this.initParameters == null) {
            return null;
        }
        return this.initParameters.get(param1);
    }

    @ManagedAttribute(value="Initial Parameters", readonly=true)
    public Map<String, String> getInitParameters() {
        return this.initParameters;
    }

    @ManagedAttribute(value="Name", readonly=true)
    public String getName() {
        return this.name;
    }

    @Override
    public synchronized void setServlet(T param1) {
        super.setServlet(param1);
        if (this.getName() == null) {
            this.setName(String.format("%s@%x", param1.getClass().getName(), param1.hashCode()));
        }
    }

    @Override
    public void addBeanByName(String param1) {
        super.addBeanByName(param1);
        if (this.name == null) {
            this.name = param1 + "-" + Integer.toHexString(this.hashCode());
        }
    }

    @Override
    public void setServletClass(Class<? extends T> param1) {
        super.setServletClass(param1);
        if (param1 != null && this.name == null) {
            this.name = param1.getName() + "-" + Integer.toHexString(this.hashCode());
        }
    }

    public void setInitParameter(String param1, String param2) {
        this.initParameters.put(param1, param2);
    }

    public void setName(String param1) {
        this.name = param1;
    }

    public void setAsyncSupported(boolean param1) {
        this.asyncSupported = param1;
    }

    public boolean isAsyncSupported() {
        return this.asyncSupported;
    }

    @Override
    public String toString() {
        return String.format("%s@%x==%s", this.name, this.hashCode(), this.toString());
    }

    protected class DynamicRegistrationImpl
    implements Registration.Dynamic {
        @Override
        public void setAsyncSupported(boolean param1) {
            ServletHolder2.this.doStop2();
            ServletHolder2.this.setAsyncSupported(param1);
        }

        @Override
        public String getClassName() {
            return ServletHolder2.this.toString();
        }

        @Override
        public String getInitParameter(String param1) {
            return ServletHolder2.this.getInitParameter(param1);
        }

        @Override
        public Map<String, String> getInitParameters() {
            return ServletHolder2.this.getInitParameters();
        }

        @Override
        public String getName() {
            return ServletHolder2.this.getName();
        }

        @Override
        public boolean setInitParameter(String param1, String param2) {
            ServletHolder2.this.doStop2();
            if (param1 == null) {
                throw new IllegalArgumentException("init parameter name required");
            }
            if (param2 == null) {
                throw new IllegalArgumentException("non-null value required for init parameter " + param1);
            }
            if (ServletHolder2.this.getInitParameter(param1) == null) {
                ServletHolder2.this.setInitParameter(param1, param2);
                return true;
            }
            return false;
        }

        @Override
        public Set<String> setInitParameters(Map<String, String> param1) {
            HashSet<String> v2;
            block5: {
                Map.Entry<String, String> v4 = null;
                ServletHolder2.this.doStop2();
                v2 = null;
                Iterator<Map.Entry<String, String>> v3 = param1.entrySet().iterator();
                boolean bl = true;
                do {
                    if (!bl || (bl = false) || !true) {
                        if (ServletHolder2.this.getInitParameter(v4.getKey()) != null) {
                            if (v2 == null) {
                                v2 = new HashSet<String>();
                            }
                            v2.add(v4.getKey());
                        }
                    }
                    if (!v3.hasNext()) break block5;
                    v4 = v3.next();
                    if (v4.getKey() != null) continue;
                    throw new IllegalArgumentException("init parameter name required");
                } while (v4.getValue() != null);
                throw new IllegalArgumentException("non-null value required for init parameter " + v4.getKey());
            }
            if (v2 == null) {
                ServletHolder2.this.getInitParameters().putAll(param1);
                return Collections.emptySet();
            }
            return v2;
        }
    }

    protected class ServletRegistrationImpl2 {
        public ServletContext getServletContext() {
            return ServletHolder2.this.getBeans().getServletContext();
        }

        public String getInitParameter(String param1) {
            return ServletHolder2.this.getInitParameter(param1);
        }
    }
}

