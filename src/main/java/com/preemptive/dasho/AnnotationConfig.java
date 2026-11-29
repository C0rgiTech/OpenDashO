package com.preemptive.dasho;

import com.preemptive.dasho.AbstractComponent;
import com.preemptive.dasho.ArrayUtils;
import com.preemptive.dasho.FilterChainHandler;
import com.preemptive.dasho.HandlerContainer;
import com.preemptive.dasho.MultipleExceptionsException;
import com.preemptive.dasho.Request;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.util.annotation.ManagedAttribute;
import org.eclipse.jetty.util.annotation.ManagedObject;

@ManagedObject(value="Handler of multiple handlers")
public class AnnotationConfig
extends AbstractComponent {
    private final boolean modified;
    public final AtomicReference<AnnotationList> annotations = new AtomicReference();

    public AnnotationConfig() {
        this(false, new FilterChainHandler[0]);
    }

    public AnnotationConfig(boolean param1, FilterChainHandler ... param2) {
        this.modified = param1;
        if (param2.length > 0) {
            this.setAnnotations(param2);
        }
    }

    @Override
    @ManagedAttribute(value="Wrapped handlers", readonly=true)
    public FilterChainHandler[] getHandlers() {
        AnnotationList v1 = this.annotations.get();
        if (v1 == null) {
            return null;
        }
        FilterChainHandler[] filterChainHandlerArray = v1.annotations;
        return filterChainHandlerArray;
    }

    public void setAnnotations(FilterChainHandler[] param1) {
        if (!this.modified && this.isStarted()) {
            throw new IllegalStateException("STARTED");
        }
        while (!this.equalsAnnotations(this.annotations.get(), this.createContextMapping(param1))) {
        }
    }

    public AnnotationList createContextMapping(FilterChainHandler[] param1) {
        if (param1 != null && param1.length != 0) {
            return new AnnotationList(param1);
        }
        return null;
    }

   public boolean equalsAnnotations(AnnotationConfig.AnnotationList param1, AnnotationConfig.AnnotationList param2) {
      if (param2 != null) {
         for (FilterChainHandler v6 : param2.annotations) {
            if (v6 == this || v6 instanceof HandlerContainer && Arrays.asList(((HandlerContainer)v6).getChildHandlers()).contains(this)) {
               throw new IllegalStateException("setHandler loop");
            }
         }

         for (FilterChainHandler var12 : param2.annotations) {
            if (var12.getWebSocketHandler() != this.getWebSocketHandler()) {
               var12.setServer(this.getWebSocketHandler());
            }
         }
      }

      if (this.annotations.compareAndSet(param1, param2)) {
         FilterChainHandler[] var8 = param1 == null ? null : param1.annotations;
         FilterChainHandler[] var10 = param2 == null ? null : param2.annotations;
         this.updateBeans(var8, var10);
         return true;
      } else {
         return false;
      }
   }

    @Override
   public void handle(String param1, Request param2, HttpServletRequest param3, HttpServletResponse param4) throws IOException, ServletException {
      if (this.isStarted()) {
         var v5 = this.annotations.get();
         if (v5 == null) {
            return;
         }

         MultipleExceptionsException v6 = null;

         for (FilterChainHandler v10 : v5.annotations) {
            try {
               v10.handle(param1, param2, param3, param4);
            } catch (RuntimeException | IOException var12) {
               throw var12;
            } catch (Exception var13) {
               if (v6 == null) {
                  v6 = new MultipleExceptionsException();
               }

               v6.addCause(var13);
            }
         }

         if (v6 != null) {
            if (v6.getCount() == 1) {
               throw new ServletException(v6.getCauseAt(0));
            }

            throw new ServletException(v6);
         }
      }
   }

    public void addAnnotation(FilterChainHandler param1) {
        FilterChainHandler[] filterChainHandlerArray;
        AnnotationList v3;
        AnnotationList v2;
        do {
            if ((v2 = this.annotations.get()) == null) {
                filterChainHandlerArray = null;
                continue;
            }
            filterChainHandlerArray = ArrayUtils.append(v2.annotations, param1);
        } while (!this.equalsAnnotations(v2, v3 = this.createContextMapping(ArrayUtils.appendTyped(filterChainHandlerArray, param1, FilterChainHandler.class))));
    }

    @Override
    public void collectComponents(List<FilterChainHandler> param1, Class<?> param2) {
        FilterChainHandler[] v3 = this.getHandlers();
        if (v3 != null) {
            int v4 = v3.length;
            int v5 = 0;
            while (v5 < v4) {
                FilterChainHandler v6 = v3[v5];
                this.addComponent(v6, param1, param2);
                ++v5;
            }
        }
    }

    @Override
    public void destroy() {
        if (!this.isStopped()) {
            throw new IllegalStateException("!STOPPED");
        }
        FilterChainHandler[] v1 = this.getChildHandlers();
        this.setAnnotations(null);
        int v2 = v1.length;
        int v3 = 0;
        while (true) {
            if (v3 >= v2) {
                super.destroy();
                return;
            }
            FilterChainHandler v4 = v1[v3];
            v4.destroy();
            ++v3;
        }
    }

    protected static class AnnotationList {
        private final FilterChainHandler[] annotations;

        public AnnotationList(FilterChainHandler[] param1) {
            this.annotations = param1;
        }

        public FilterChainHandler[] getAnnotations() {
            return this.annotations;
        }
    }

}
