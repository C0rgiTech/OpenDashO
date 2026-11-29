package com.preemptive.dasho.support.reflect;

import java.lang.reflect.Method;

public final class ReflectiveMethodInvoker {
    private final Method method;

    private static Class loadClass(String param0) {
        Class<?> v1 = null;
        try {
            return Class.forName(param0);
        }
        catch (ClassNotFoundException classNotFoundException) {
            return v1;
        }
    }

    public ReflectiveMethodInvoker(String param1, String param2, Class[] param3) {
        this(ReflectiveMethodInvoker.loadClass(param1), param2, param3);
    }

    public ReflectiveMethodInvoker(Class param1, String param2, Class[] param3) {
        Method v4 = null;
        if (param1 != null) {
            try {
                v4 = param1.getMethod(param2, param3);
            }
            catch (Exception exception) {}
        }
        this.method = v4;
    }

    public final Object invokeNoArgs(Object param1) {
        return this.invoke(param1, null);
    }

    public final Object invoke(Object param1, Object[] param2) {
        if (this.method == null) return null;
        try {
            return this.method.invoke(param1, param2);
        }
        catch (Exception exception) {
            return null;
        }
    }
}
