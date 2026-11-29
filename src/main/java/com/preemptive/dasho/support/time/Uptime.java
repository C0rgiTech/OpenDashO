package com.preemptive.dasho.support.time;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class Uptime {
    private static final Uptime INSTANCE = new Uptime();
    private Source source;

    public static Uptime getInstance() {
        return INSTANCE;
    }

    private Uptime() {
        try {
            this.source = new ReflectiveUptime();
            return;
        }
        catch (UnsupportedOperationException v1) {
            System.err.printf("Defaulting Uptime to NOIMPL due to (%s) %s%n", v1.getClass().getName(), v1.getMessage());
            this.source = null;
            return;
        }
    }

    public static long currentUptime() {
        Uptime v0 = Uptime.getInstance();
        if (v0 == null || v0.source == null) {
            return -1L;
        }
        return v0.source.read();
    }

    public static class ReflectiveUptime
    implements Source {
        public Object runtimeMxBean;
        public Method getUptimeMethod;

        public ReflectiveUptime() {
            Method v5;
            Class[] v4;
            Class<?> v3;
            Class<?> v2;
            ClassLoader v1 = Thread.currentThread().getContextClassLoader();
            try {
                v2 = Class.forName("java.lang.management.ManagementFactory", true, v1);
                v3 = Class.forName("java.lang.management.RuntimeMXBean", true, v1);
                v4 = new Class[]{};
                v5 = v2.getMethod("getRuntimeMXBean", v4);
                if (v5 == null) {
                    throw new UnsupportedOperationException("method getRuntimeMXBean() not found");
                }
                this.runtimeMxBean = v5.invoke(v2, new Object[0]);
                if (this.runtimeMxBean == null) {
                    throw new UnsupportedOperationException("getRuntimeMXBean() method returned null");
                }
                this.getUptimeMethod = v3.getMethod("getUptime", v4);
            }
            catch (ClassNotFoundException | IllegalAccessException | IllegalArgumentException | NoClassDefFoundError | NoSuchMethodException | SecurityException | InvocationTargetException v6) {
                throw new UnsupportedOperationException("Implementation not available in this environment", v6);
            }
        }

        @Override
        public long read() {
            long l;
            try {
                l = (Long)this.getUptimeMethod.invoke(this.runtimeMxBean, new Object[0]);
            }
            catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException exception) {
                return -1L;
            }
            return l;
        }
    }

    public static interface Source {
        public long read();
    }
}
