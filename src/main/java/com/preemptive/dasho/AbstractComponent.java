package com.preemptive.dasho;

import com.preemptive.dasho.AbstractHandler;
import com.preemptive.dasho.AsyncOperationListener;
import com.preemptive.dasho.CancellableTask;
import com.preemptive.dasho.FilterChainHandler;
import com.preemptive.dasho.HandlerContainer;
import com.preemptive.dasho.JettyHttpServer;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.MultipleExceptionsException;
import com.preemptive.dasho.ResourceLoader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public abstract class AbstractComponent
extends AbstractHandler
implements HandlerContainer {
    private static final Logger LOG = ResourceLoader.getLogger(AbstractComponent.class);

    @Override
    public FilterChainHandler[] getChildHandlers() {
        ArrayList<FilterChainHandler> v1 = new ArrayList<FilterChainHandler>();
        this.collectComponents(v1, null);
        return v1.toArray(new FilterChainHandler[v1.size()]);
    }

    @Override
    public FilterChainHandler[] getChildHandlersByClass(Class<?> param1) {
        ArrayList<FilterChainHandler> v2 = new ArrayList<FilterChainHandler>();
        this.collectComponents(v2, param1);
        return v2.toArray(new FilterChainHandler[v2.size()]);
    }

    public <T extends FilterChainHandler> T getComponent(Class<T> param1) {
        ArrayList<FilterChainHandler> v2 = new ArrayList<FilterChainHandler>();
        this.collectComponents(v2, param1);
        if (v2.isEmpty()) {
            return null;
        }
        return (T)((FilterChainHandler)v2.get(0));
    }

    public void collectComponents(List<FilterChainHandler> param1, Class<?> param2) {
    }

    public void addComponent(FilterChainHandler param1, List<FilterChainHandler> param2, Class<?> param3) {
        if (param1 == null) {
            return;
        }
        if (param3 == null || param3.isAssignableFrom(param1.getClass())) {
            param2.add(param1);
        }
        if (param1 instanceof AbstractComponent) {
            ((AbstractComponent)param1).collectComponents(param2, param3);
            return;
        }
        if (!(param1 instanceof HandlerContainer)) return;
        HandlerContainer v4 = (HandlerContainer)((Object)param1);
        FilterChainHandler[] v5 = param3 == null ? v4.getChildHandlers() : v4.getChildHandlersByClass(param3);
        param2.addAll(Arrays.asList(v5));
    }

    @Override
    public void setServer(JettyHttpServer param1) {
        if (param1 == this.getWebSocketHandler()) {
            return;
        }
        if (this.isStarted()) {
            throw new IllegalStateException("STARTED");
        }
        super.setServer(param1);
        FilterChainHandler[] v2 = this.getHandlers();
        if (v2 != null) {
            for (FilterChainHandler v5 : v2) {
                v5.setServer(param1);
            }
        }
    }

   public void stopComponents(List<Future<Void>> param1) throws MultipleExceptionsException {
      MultipleExceptionsException v2 = null;
      var v3 = this.getChildHandlersByClass(CancellableTask.class);
      if (param1 == null) {
         param1 = new ArrayList(v3.length);
      }

      for (Object v7 : v3) {
         param1.add(((CancellableTask)v7).startTask());
      }

      long v8 = this.getStopTimeout();
      if (v8 > 0L) {
         long v10 = System.currentTimeMillis() + v8;
         if (LOG.isDebugEnabled()) {
            LOG.debug("Graceful shutdown {} by ", this, new Date(v10));
         }

         for (Future<Void> v13 : param1) {
            try {
               if (!v13.isDone()) {
                  v13.get(Math.max(1L, v10 - System.currentTimeMillis()), TimeUnit.MILLISECONDS);
               }
            } catch (Exception var15) {
               if (v13 instanceof AsyncOperationListener && !v13.isDone()) {
                  ((AsyncOperationListener)v13).onFailure(var15);
               }

               if (v2 == null) {
                  v2 = new MultipleExceptionsException();
               }

               v2.addCause(var15);
            }
         }
      }

      for (Future<Void> var17 : param1) {
         if (!var17.isDone()) {
            var17.cancel(true);
         }
      }

      if (v2 != null) {
         v2.clearCauses();
      }
   }
}

