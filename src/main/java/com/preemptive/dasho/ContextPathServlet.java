package com.preemptive.dasho;

import com.preemptive.dasho.AnnotationConfig;
import com.preemptive.dasho.ArrayUtils;
import com.preemptive.dasho.ContextHandler;
import com.preemptive.dasho.DexConstantPool;
import com.preemptive.dasho.FilterChainHandler;
import com.preemptive.dasho.GuardedExecutor;
import com.preemptive.dasho.HandlerContainer;
import com.preemptive.dasho.HeaderMap;
import com.preemptive.dasho.Logger;
import com.preemptive.dasho.Request;
import com.preemptive.dasho.ResourceLoader;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.annotation.ManagedOperation;

@ManagedObject(value="Context Handler Collection")
public class ContextPathServlet
extends AnnotationConfig {
    private static final Logger LOGGER = ResourceLoader.getLogger(ContextPathServlet.class);
    private final GuardedExecutor mappings = new GuardedExecutor();
    @Deprecated
    private Class<? extends ContextHandler> contextClass = ContextHandler.class;

    public ContextPathServlet() {
        super(true, new FilterChainHandler[0]);
    }

    @ManagedOperation(description="Update the mapping of context path to context")
    public void updateMapping() {
        this.mappings.execute(() -> {
            AnnotationConfig.AnnotationList v1 = (AnnotationConfig.AnnotationList)this.annotations.get();
            while (v1 != null && !this.equalsAnnotations(v1, this.createContextMapping(v1.getAnnotations()))) {
                v1 = (AnnotationConfig.AnnotationList)this.annotations.get();
            }
        });
    }

    @Override
   public AnnotationConfig.AnnotationList createContextMapping(FilterChainHandler[] param1) {
      if (param1 == null || param1.length == 0) {
         return null;
      }
      Map<String, ContextBinding[]> v2 = new HashMap<String, ContextBinding[]>();

      for (FilterChainHandler v6 : param1) {
         ContextBinding v7 = new ContextBinding(v6);

         for (String v9 : v7.getContexts()) {
            ContextBinding[] v10 = v2.get(v9);
            v2.put(v9, (ContextBinding[])ArrayUtils.appendTyped(v10, v7, ContextBinding.class));
         }
      }

      for (Map.Entry<String, ContextBinding[]> var16 : v2.entrySet()) {
         ContextBinding[] var18 = var16.getValue();
         ContextBinding[] var22 = new ContextBinding[var18.length];
         int var26 = 0;

         for (ContextBinding v11 : var18) {
            if (v11.isEmpty()) {
               var22[var26++] = v11;
            }
         }

         for (ContextBinding var34 : var18) {
            if (!var34.isEmpty()) {
               var22[var26++] = var34;
            }
         }

         var16.setValue(var22);
      }

      int var15 = 512;
      ContextMapping var17;

      label78:
      while (true) {
         var17 = new ContextMapping(param1, var15);

         for (Map.Entry<String, ContextBinding[]> var23 : v2.entrySet()) {
            if (!var17.entryCache.put(String.valueOf(var23.getKey()).substring(1), var23)) {
               var15 += 512;
               continue label78;
            }
         }
         break;
      }

      if (LOGGER.isDebugEnabled()) {
         for (String var24 : var17.entryCache.keySet()) {
            LOGGER.debug("{}->{}", var24, Arrays.asList(var17.entryCache.getFirst(var24).getValue()));
         }
      }

      for (ContextBinding[] var21 : v2.values()) {
         for (ContextBinding var33 : var21) {
            for (ContextHandler v14 : var33.getBindings()) {
               var17.servletMap.put(v14, var33.getServlet());
            }
         }
      }

      return var17;
   }

    @Override
   public void handle(String param1, Request param2, HttpServletRequest param3, HttpServletResponse param4) throws IOException, ServletException {
      var v5 = (ContextPathServlet.ContextMapping)this.annotations.get();
      if (v5 != null) {
         FilterChainHandler[] v6 = v5.getAnnotations();
         if (v6 != null && v6.length != 0) {
            if (v6.length == 1) {
               v6[0].handle(param1, param2, param3, param4);
            } else {
               var v7 = param2.getAuthentication();
               if (v7.isReady()) {
                  var v8 = v7.getAsyncContext();
                  if (v8 != null) {
                     FilterChainHandler var18 = v5.servletMap.get(v8);
                     if (var18 == null) {
                        v8.handle(param1, param2, param3, param4);
                     } else {
                        var18.handle(param1, param2, param3, param4);
                     }

                     return;
                  }
               }

               if (param1.startsWith("/")) {
                  var var16 = v5.entryCache;
                  if (var16 == null) {
                     return;
                  }

                  int v9 = param1.length() - 1;

                  while (v9 >= 0) {
                     Map.Entry<String, ContextBinding[]> v10 = var16.getSubsequence(param1, 1, v9);
                     if (v10 == null) {
                        break;
                     }

                     int v11 = v10.getKey().length();
                     if (v11 == 1 || param1.length() == v11 || param1.charAt(v11) == '/') {
                        for (ContextBinding v15 : v10.getValue()) {
                           v15.getServlet().handle(param1, param2, param3, param4);
                           if (param2.isInputAvailable()) {
                              return;
                           }
                        }
                     }

                     v9 = v11 - 2;
                  }
               } else {
                  for (FilterChainHandler var20 : v6) {
                     var20.handle(param1, param2, param3, param4);
                     if (param2.isInputAvailable()) {
                        return;
                     }
                  }
               }
            }
         }
      }
   }

    private static class ContextMapping
    extends AnnotationConfig.AnnotationList {
        private final Map<ContextHandler, FilterChainHandler> servletMap = new HashMap<ContextHandler, FilterChainHandler>();
        private final HeaderMap<Map.Entry<String, ContextBinding[]>> entryCache;

        private ContextMapping(FilterChainHandler[] param1, int param2) {
            super(param1);
            this.entryCache = new DexConstantPool<Map.Entry<String, ContextBinding[]>>(false, param2);
        }

        public static /* synthetic */ HeaderMap getEntryFor(ContextMapping param0) {
            return param0.entryCache;
        }

        public static /* synthetic */ Map toMap(ContextMapping param0) {
            return param0.servletMap;
        }
    }

    private static final class ContextBinding {
        private final FilterChainHandler servlet;
        private final ContextHandler[] contexts;

        public ContextBinding(FilterChainHandler param1) {
            this.servlet = param1;
            if (param1 instanceof ContextHandler) {
                this.contexts = new ContextHandler[]{(ContextHandler)param1};
                return;
            }
            if (!(param1 instanceof HandlerContainer)) {
                this.contexts = new ContextHandler[0];
                return;
            }
            FilterChainHandler[] v2 = ((HandlerContainer)((Object)param1)).getChildHandlersByClass(ContextHandler.class);
            this.contexts = new ContextHandler[v2.length];
            System.arraycopy(v2, 0, this.contexts, 0, v2.length);
        }

        public final Set<String> getContexts() {
            HashSet<String> v1 = new HashSet<String>();
            ContextHandler[] v2 = this.contexts;
            int v3 = v2.length;
            int v4 = 0;
            while (v4 < v3) {
                ContextHandler v5 = v2[v4];
                v1.add(v5.getContextPath());
                ++v4;
            }
            return v1;
        }

        public final boolean isEmpty() {
            ContextHandler v4;
            ContextHandler[] v1 = this.contexts;
            int v2 = v1.length;
            int v3 = 0;
            boolean bl = true;
            do {
                if (!bl || (bl = false) || !true) {
                    ++v3;
                }
                if (v3 < v2) continue;
                return false;
            } while ((v4 = v1[v3]).getVirtualHosts() == null || v4.getVirtualHosts().length <= 0);
            return true;
        }

        public final ContextHandler[] getBindings() {
            return this.contexts;
        }

        public final FilterChainHandler getServlet() {
            return this.servlet;
        }

        public String toString() {
            return String.format("{%s,%s}", this.servlet, Arrays.asList(this.contexts));
        }
    }
}

