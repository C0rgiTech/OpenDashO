package org.eclipse.jetty.util.component;

import com.preemptive.dasho.StringCache;
import java.io.IOException;
import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.stream.Stream;
import org.eclipse.jetty.util.annotation.ManagedObject;
import org.eclipse.jetty.util.component.AbstractLifeCycle;
import org.eclipse.jetty.util.component.Container;
import org.eclipse.jetty.util.component.ContainerLifeCycle;
import org.eclipse.jetty.util.component.LifeCycle;

@ManagedObject(value="Dumpable Object")
public interface Dumpable {
    public void dump(Appendable var1, String var2) throws IOException;

    default public String dumpSelf() {
        return this.toString();
    }

    public static void dumpObject(Appendable param0, Object param1) throws IOException {
        try {
            String v2;
            if (param1 == null) {
                v2 = "null";
            } else if (param1 instanceof Dumpable) {
                v2 = ((Dumpable)param1).dumpSelf();
                v2 = StringCache.replaceAll(v2, "\r\n", "|");
                v2 = StringCache.replaceChar(v2, '\n', '|');
            } else if (param1 instanceof Collection) {
                v2 = String.format("%s@%x(size=%d)", param1.getClass().getName(), param1.hashCode(), ((Collection)param1).size());
            } else if (param1.getClass().isArray()) {
                v2 = String.format("%s@%x[size=%d]", param1.getClass().getComponentType(), param1.hashCode(), Array.getLength(param1));
            } else if (param1 instanceof Map) {
                v2 = String.format("%s@%x{size=%d}", param1.getClass().getName(), param1.hashCode(), ((Map)param1).size());
            } else {
                v2 = String.valueOf(param1);
                v2 = StringCache.replaceAll(v2, "\r\n", "|");
                v2 = StringCache.replaceChar(v2, '\n', '|');
            }
            if (!(param1 instanceof LifeCycle)) {
                param0.append(v2).append("\n");
                return;
            }
            param0.append(v2).append(" - ").append(AbstractLifeCycle.getStateFor((LifeCycle)param1)).append("\n");
            return;
        }
        catch (Throwable v2) {
            param0.append("=> ").append(v2.toString()).append("\n");
            return;
        }
    }

   static void dump(Appendable param0, String param1, Object param2, Object... param3) throws IOException {
      dumpObject(param0, param2);
      int v4 = param3 == null ? 0 : param3.length;
      if (param2 instanceof Stream) {
         param2 = ((Stream)param2).toArray();
      }

      if (param2 instanceof Array) {
         param2 = Arrays.asList((Object[])param2);
      }

      if (param2 instanceof Container) {
         dumpContainerBeans(param0, param1, (Container)param2, v4 == 0);
      }

      if (param2 instanceof Iterable) {
         dumpIterable(param0, param1, (Iterable<?>)param2, v4 == 0);
      } else if (param2 instanceof Map) {
         dumpMap(param0, param1, (Map<?, ?>)param2, v4 == 0);
      }

      if (v4 != 0) {
         int v5 = 0;

         for (Object v8 : param3) {
            v5++;
            var v9 = param1 + (v5 < v4 ? "|  " : "   ");
            param0.append(param1).append("+> ");
            if (v8 instanceof Dumpable) {
               ((Dumpable)v8).dump(param0, v9);
            } else {
               dump(param0, v9, v8);
            }
         }
      }
   }

   static void dumpContainerBeans(Appendable param0, String param1, Container param2, boolean param3) throws IOException {
      var v4 = param2 instanceof ContainerLifeCycle ? (ContainerLifeCycle)param2 : null;
      var v5 = param2.getBeans().iterator();

      while (v5.hasNext()) {
         var v6 = v5.next();
         if (!(param2 instanceof Dumpable.DumpableContainer) || ((Dumpable.DumpableContainer)param2).isDumpable(v6)) {
            var v7 = param1 + (!v5.hasNext() && param3 ? "   " : "|  ");
            if (v6 instanceof LifeCycle) {
               if (param2.isManaged(v6)) {
                  param0.append(param1).append("+= ");
                  if (v6 instanceof Dumpable) {
                     ((Dumpable)v6).dump(param0, v7);
                  } else {
                     dump(param0, v7, v6);
                  }
               } else if (v4 != null && v4.isAuto(v6)) {
                  param0.append(param1).append("+? ");
                  if (v6 instanceof Dumpable) {
                     ((Dumpable)v6).dump(param0, v7);
                  } else {
                     dump(param0, v7, v6);
                  }
               } else {
                  param0.append(param1).append("+~ ");
                  dumpObject(param0, v6);
               }
            } else if (v4 != null && v4.isUnmanaged(v6)) {
               param0.append(param1).append("+~ ");
               dumpObject(param0, v6);
            } else {
               param0.append(param1).append("+- ");
               if (v6 instanceof Dumpable) {
                  ((Dumpable)v6).dump(param0, v7);
               } else {
                  dump(param0, v7, v6);
               }
            }
         }
      }
   }

    public static void dumpIterable(Appendable param0, String param1, Iterable<?> param2, boolean param3) throws IOException {
        Iterator<?> v4 = param2.iterator();
        while (v4.hasNext()) {
            var v5 = v4.next();
            String v6 = param1 + (!v4.hasNext() && param3 ? "   " : "|  ");
            param0.append(param1).append("+: ");
            if (v5 instanceof Dumpable) {
                ((Dumpable)v5).dump(param0, v6);
            } else {
                dump(param0, v6, v5, new Object[0]);
            }
        }
    }

   static void dumpMap(Appendable param0, String param1, Map<?, ?> param2, boolean param3) throws IOException {
      var v4 = param2.entrySet().iterator();

      while (v4.hasNext()) {
         Map.Entry<?, ?> v5 = (Map.Entry<?, ?>)v4.next();
         var v6 = param1 + (!v4.hasNext() && param3 ? "   " : "|  ");
         param0.append(param1).append("+@ ").append(String.valueOf(v5.getKey())).append(" = ");
         var v7 = v5.getValue();
         if (v7 instanceof Dumpable) {
            ((Dumpable)v7).dump(param0, v6);
         } else {
            dump(param0, v6, v7);
         }
      }
   }

    public static interface DumpableContainer
    extends Dumpable {
        default public boolean isDumpable(Object param1) {
            return true;
        }
    }

}
