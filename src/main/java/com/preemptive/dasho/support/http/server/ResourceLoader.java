package com.preemptive.dasho.support.http.server;

import com.preemptive.dasho.support.reflect.ClassLoaderUtils;
import com.preemptive.dasho.support.logging.Logger;
import com.preemptive.dasho.support.time.Uptime;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.Collections;
import java.util.Enumeration;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.eclipse.jetty.util.annotation.ManagedAttribute;

public class ResourceLoader {
    public static String name;
    public static boolean initialized;
    public static final Properties properties;
    private static final ConcurrentMap<String, Logger> cache;
    private static boolean reloadable;
    private static Logger log;

    private static void loadProperties(String param0, Properties param1) {
        URL v2 = ClassLoaderUtils.getResource(param0);
        if (v2 == null) return;
        try (InputStream v3 = v2.openStream()) {
            Properties v4 = new Properties();
            v4.load(v3);
            for (Object v6 : v4.keySet()) {
                Object v7 = v4.get(v6);
                if (v7 == null) continue;
                param1.put(v6, v7);
            }
        }
        catch (IOException v5) {
            System.err.println("[WARN] Error loading logging config: " + v2);
            v5.printStackTrace();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
   public static void reset() {
      var v0 = ResourceLoader.class;
      synchronized (ResourceLoader.class){} // $VF: monitorenter

      Throwable var10000;
      label199: {
         try {
            if (reloadable) {
               // $VF: monitorexit
               return;
            }
         } catch (Throwable var19) {
            var10000 = var19;
            break label199;
         }

         try {
            reloadable = true;
            boolean v1 = Boolean.parseBoolean(properties.getProperty("org.eclipse.jetty.util.log.announce", "true"));

            try {
               var v2 = ClassLoaderUtils.loadRelatedClass(ResourceLoader.class, name);
               if (log == null || !log.getClass().equals(v2)) {
                  log = (Logger)v2.getDeclaredConstructor().newInstance();
                  if (v1) {
                     log.debug("Logging to {} via {}", log, v2.getName());
                  }
               }
            } catch (Throwable var17) {
               reportFailure(var17);
            }

            if (v1 && log != null) {
               log.info(String.format("Logging initialized @%dms to %s", Uptime.currentUptime(), log.getClass().getName()));
            }

            // $VF: monitorexit
         } catch (Throwable var18) {
            var10000 = var18;
            break label199;
         }

         Objects.requireNonNull(log, "Root Logger may not be null");
         return;
      }

      while (true) {
         try {
            var v3 = var10000;
            // $VF: monitorexit
            throw v3;
         } catch (Throwable var16) {
            var10000 = var16;
            continue;
         }
      }
   }

    private static void reportFailure(Throwable param0) {
        if (initialized) {
            param0.printStackTrace();
        }
        if (log != null) {
            return;
        }
        log = new ConsoleLog();
    }

    public static Logger getLog() {
        ResourceLoader.reset();
        return log;
    }

    public static Logger getLogger(Class<?> param0) {
        return ResourceLoader.getNamedLogger(param0.getName());
    }

    public static Logger getNamedLogger(String param0) {
        ResourceLoader.reset();
        Logger v1 = null;
        if (param0 == null) {
            v1 = log;
        }
        if (v1 == null) {
            v1 = (Logger)cache.get(param0);
        }
        if (v1 == null && log != null) {
            v1 = log.getLogger(param0);
        }
        Objects.requireNonNull(v1, "Logger with name [" + param0 + "]");
        return v1;
    }

    public static ConcurrentMap<String, Logger> getCache() {
        return cache;
    }

    @ManagedAttribute(value="list of all instantiated loggers")
    public static Map<String, Logger> getEntries() {
        return Collections.unmodifiableMap(cache);
    }

    public static Properties getProperties() {
        return properties;
    }

    static {
        properties = new Properties();
        cache = new ConcurrentHashMap<String, Logger>();
        AccessController.doPrivileged(new PrivilegedAction<Object>(){

            @Override
            public Object run() {
                ResourceLoader.loadProperties("jetty-logging.properties", properties);
                String v1 = System.getProperty("os.name");
                if (v1 != null && v1.length() > 0) {
                    v1 = v1.toLowerCase(Locale.ENGLISH).replace(' ', '-');
                    ResourceLoader.loadProperties("jetty-logging-" + v1 + ".properties", properties);
                }
                Enumeration<?> v2 = System.getProperties().propertyNames();
                while (true) {
                    if (!v2.hasMoreElements()) {
                        name = properties.getProperty("org.eclipse.jetty.util.log.class", "org.eclipse.jetty.util.log.Slf4jLog");
                        initialized = Boolean.parseBoolean(properties.getProperty("org.eclipse.jetty.util.log.IGNORED", "false"));
                        return null;
                    }
                    String v3 = (String)v2.nextElement();
                    String v4 = System.getProperty(v3);
                    if (v4 == null) continue;
                    properties.setProperty(v3, v4);
                }
            }
        });
    }
}
